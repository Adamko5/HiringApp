package com.hiringapp.notification.service

import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.databind.node.ObjectNode
import com.hiringapp.notification.exception.NotificationValidationException
import com.hiringapp.notification.persistence.model.NotificationChannel
import com.hiringapp.notification.persistence.model.NotificationDbo
import com.hiringapp.notification.persistence.model.NotificationPreferenceDbo
import com.hiringapp.notification.persistence.model.NotificationPreferenceId
import com.hiringapp.notification.persistence.model.NotificationType
import com.hiringapp.notification.persistence.repository.NotificationPreferenceRepository
import com.hiringapp.notification.persistence.repository.NotificationRepository
import com.hiringapp.notification.sse.NotificationEvent
import com.hiringapp.notification.sse.SseConnectionRegistry
import jakarta.transaction.Transactional
import org.slf4j.LoggerFactory
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import java.time.Instant
import java.util.UUID

@Service
class NotificationService(
    private val notificationRepository: NotificationRepository,
    private val notificationPreferenceRepository: NotificationPreferenceRepository,
    private val sseConnectionRegistry: SseConnectionRegistry,
    private val objectMapper: ObjectMapper,
    private val emailInternalClient: EmailInternalClient,
) {
    private val log = LoggerFactory.getLogger(javaClass)

    data class CreateNotificationRequest(
        val recipientUserId: UUID,
        val type: String,
        val title: String,
        val body: String? = null,
        val payload: String = "{}",
        val dedupeKey: String? = null,
        val recipientEmail: String? = null,
    )

    data class NotificationPreference(
        val userId: UUID,
        val notificationType: String,
        val channel: String,
        val enabled: Boolean,
        val defaultEnabled: Boolean,
        val mandatory: Boolean,
        val updatedAt: Instant?,
    )

    private data class PreferencePolicy(
        val notificationType: NotificationType,
        val channel: NotificationChannel,
    ) {
        val defaultEnabled: Boolean = notificationType.defaultEnabled
        val mandatory: Boolean = notificationType.mandatory
    }

    fun listNotifications(
        recipientUserId: UUID,
        unreadOnly: Boolean = false,
        pageable: Pageable = Pageable.ofSize(20),
    ): Page<NotificationDbo> =
        if (unreadOnly) {
            notificationRepository.findUnreadByRecipientUserId(recipientUserId, pageable)
        } else {
            notificationRepository.findByRecipientUserIdOrderByCreatedAtDesc(recipientUserId, pageable)
        }

    fun getUnreadCount(recipientUserId: UUID): Long = notificationRepository.countUnreadByRecipientUserId(recipientUserId)

    fun findById(
        recipientUserId: UUID,
        id: UUID,
    ): NotificationDbo? = notificationRepository.findByRecipientUserIdAndId(recipientUserId, id)

    @Transactional
    fun markAsRead(
        recipientUserId: UUID,
        id: UUID,
    ): Boolean {
        val updated = notificationRepository.markOneAsRead(recipientUserId, id, Instant.now())
        if (updated == 0) return false

        sseConnectionRegistry.publish(
            recipientUserId,
            NotificationEvent.UnreadCountChanged(notificationRepository.countUnreadByRecipientUserId(recipientUserId)),
        )
        return true
    }

    @Transactional
    fun markAllAsRead(recipientUserId: UUID): Int {
        val updated = notificationRepository.markAllAsRead(recipientUserId, Instant.now())
        if (updated > 0) {
            sseConnectionRegistry.publish(
                recipientUserId,
                NotificationEvent.UnreadCountChanged(0L),
            )
        }
        return updated
    }

    @Transactional
    fun delete(
        recipientUserId: UUID,
        id: UUID,
    ): Boolean {
        val notification =
            notificationRepository.findByRecipientUserIdAndId(recipientUserId, id)
                ?: return false

        notificationRepository.delete(notification)
        sseConnectionRegistry.publish(
            recipientUserId,
            NotificationEvent.UnreadCountChanged(notificationRepository.countUnreadByRecipientUserId(recipientUserId)),
        )
        return true
    }

    @Transactional
    fun createNotification(request: CreateNotificationRequest): NotificationDbo? {
        validateNotificationType(request.type)
        validatePayload(request.payload)

        if (request.dedupeKey != null) {
            val existing =
                notificationRepository.findByRecipientUserIdAndDedupeKey(
                    request.recipientUserId,
                    request.dedupeKey,
                )
            if (existing != null) {
                return null
            }
        }

        val preference =
            notificationPreferenceRepository
                .findById(
                    NotificationPreferenceId(
                        userId = request.recipientUserId,
                        notificationType = request.type,
                        channel = NotificationChannel.IN_APP.channel,
                    ),
                ).orElse(null)
        val policy = preferencePolicy(request.type, NotificationChannel.IN_APP.channel)

        if (!policy.mandatory && preference != null && !preference.enabled) {
            return null
        }

        val notification =
            NotificationDbo(
                recipientUserId = request.recipientUserId,
                type = request.type,
                title = request.title,
                body = request.body,
                payload = request.payload,
                dedupeKey = request.dedupeKey,
            )

        val saved =
            try {
                notificationRepository.save(notification)
            } catch (exception: DataIntegrityViolationException) {
                if (request.dedupeKey != null) return null
                throw exception
            }

        sseConnectionRegistry.publish(
            request.recipientUserId,
            NotificationEvent.NewNotification(saved),
        )
        sseConnectionRegistry.publish(
            request.recipientUserId,
            NotificationEvent.UnreadCountChanged(
                notificationRepository.countUnreadByRecipientUserId(request.recipientUserId),
            ),
        )

        // Dispatch email notification if EMAIL channel is enabled for this type
        dispatchEmailIfEnabled(request)

        return saved
    }

    fun publishInitialUnreadCount(userId: UUID) {
        sseConnectionRegistry.publish(
            userId,
            NotificationEvent.UnreadCountChanged(notificationRepository.countUnreadByRecipientUserId(userId)),
        )
    }

    fun getPreferences(userId: UUID): List<NotificationPreference> {
        val explicitPreferences =
            notificationPreferenceRepository
                .findByUserId(userId)
                .associateBy { NotificationPreferenceId(userId, it.notificationType, it.channel) }

        return preferencePolicies().map { policy ->
            val id = NotificationPreferenceId(userId, policy.notificationType.type, policy.channel.channel)
            explicitPreferences[id].toPreference(userId, policy)
        }
    }

    @Transactional
    fun upsertPreference(
        userId: UUID,
        notificationType: String,
        channel: String,
        enabled: Boolean,
    ): NotificationPreference {
        validateNotificationType(notificationType)
        validateChannel(channel)
        val policy = preferencePolicy(notificationType, channel)

        val preference =
            NotificationPreferenceDbo(
                userId = userId,
                notificationType = notificationType,
                channel = channel,
                enabled = if (policy.mandatory) true else enabled,
            )
        return notificationPreferenceRepository.save(preference).toPreference(userId, policy)
    }

    private fun validateNotificationType(type: String) {
        if (NotificationType.fromType(type) == null) {
            throw NotificationValidationException("Unknown notification type: $type")
        }
    }

    private fun validateChannel(channel: String) {
        if (NotificationChannel.fromChannel(channel) == null) {
            throw NotificationValidationException("Unknown notification channel: $channel")
        }
    }

    private fun validatePayload(payload: String) {
        val node =
            try {
                objectMapper.readTree(payload)
            } catch (_: Exception) {
                throw NotificationValidationException("Notification payload must be valid JSON.")
            }
        if (node !is ObjectNode) {
            throw NotificationValidationException("Notification payload must be a JSON object.")
        }
    }

    private fun preferencePolicies(): List<PreferencePolicy> =
        NotificationType.entries.flatMap { type ->
            listOf(
                PreferencePolicy(type, NotificationChannel.IN_APP),
                PreferencePolicy(type, NotificationChannel.EMAIL),
            )
        }

    private fun preferencePolicy(
        notificationType: String,
        channel: String,
    ): PreferencePolicy {
        val type =
            NotificationType.fromType(notificationType)
                ?: throw NotificationValidationException("Unknown notification type: $notificationType")
        val notificationChannel =
            NotificationChannel.fromChannel(channel)
                ?: throw NotificationValidationException("Unknown notification channel: $channel")

        return PreferencePolicy(type, notificationChannel)
    }

    private fun dispatchEmailIfEnabled(request: CreateNotificationRequest) {
        val recipientEmail = request.recipientEmail ?: run {
            log.debug("No recipientEmail provided, skipping email dispatch for notification type={}", request.type)
            return
        }

        val emailPreference =
            notificationPreferenceRepository
                .findById(
                    NotificationPreferenceId(
                        userId = request.recipientUserId,
                        notificationType = request.type,
                        channel = NotificationChannel.EMAIL.channel,
                    ),
                ).orElse(null)

        val emailPolicy = preferencePolicy(request.type, NotificationChannel.EMAIL.channel)

        if (!emailPolicy.mandatory && emailPreference != null && !emailPreference.enabled) {
            log.debug(
                "EMAIL channel disabled for type={} userId={}",
                request.type,
                request.recipientUserId,
            )
            return
        }

        // Email sending failure must NOT fail notification creation — log and continue
        try {
            emailInternalClient.sendTemplate(
                to = recipientEmail,
                toUserId = request.recipientUserId,
                templateName = "notification_${request.type.lowercase()}",
                templateVariables =
                    mapOf(
                        "subject" to request.title,
                        "notificationTitle" to request.title,
                        "notificationBody" to (request.body ?: ""),
                        "notificationType" to request.type,
                        "payload" to request.payload,
                        "recipientUserId" to request.recipientUserId.toString(),
                    ),
                dedupeKey = request.dedupeKey?.let { "email-$it" },
            )
        } catch (e: Exception) {
            log.warn(
                "Failed to dispatch email for notification type={} userId={}: {}",
                request.type,
                request.recipientUserId,
                e.message,
            )
        }
    }

    private fun NotificationPreferenceDbo?.toPreference(
        userId: UUID,
        policy: PreferencePolicy,
    ): NotificationPreference =
        NotificationPreference(
            userId = userId,
            notificationType = policy.notificationType.type,
            channel = policy.channel.channel,
            enabled = if (policy.mandatory) true else this?.enabled ?: policy.defaultEnabled,
            defaultEnabled = policy.defaultEnabled,
            mandatory = policy.mandatory,
            updatedAt = this?.updatedAt,
        )
}
