package com.hiringapp.employer.service.notification

import com.hiringapp.shared.auth.RoleCode
import com.hiringapp.shared.auth.UserAccountStatus
import com.hiringapp.shared.auth.internal.InternalTokenHeaders
import com.hiringapp.shared.auth.internal.InternalTokenService
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import org.springframework.web.client.RestClient
import java.util.UUID

@Service
class NotificationInternalClient(
    @Value("\${app.services.notification.base-url}") notificationServiceUrl: String,
    private val internalTokenService: InternalTokenService,
) {
    private val log = LoggerFactory.getLogger(javaClass)

    private val restClient: RestClient =
        RestClient
            .builder()
            .baseUrl("$notificationServiceUrl/api/internal/notification")
            .build()

    fun createNotification(
        actorUserId: UUID,
        actorEmail: String,
        recipientUserId: UUID,
        type: String,
        title: String,
        body: String? = null,
        payload: String = "{}",
        dedupeKey: String? = null,
        recipientEmail: String? = null,
    ): Boolean {
        val internalToken =
            internalTokenService.createToken(
                userId = actorUserId,
                email = actorEmail,
                displayName = actorEmail,
                roles = setOf(RoleCode.EMPLOYER),
                status = UserAccountStatus.ACTIVE,
            )

        return try {
            val response =
                restClient
                    .post()
                    .uri("/notifications")
                    .header(InternalTokenHeaders.INTERNAL_TOKEN, internalToken)
                    .body(
                        CreateNotificationRequest(
                            recipientUserId = recipientUserId,
                            type = type,
                            title = title,
                            body = body,
                            payload = payload,
                            dedupeKey = dedupeKey,
                            recipientEmail = recipientEmail,
                        ),
                    ).retrieve()
                    .toBodilessEntity()

            log.info(
                "Created notification type={} for recipient={} status={}",
                type,
                recipientUserId,
                response.statusCode,
            )
            true
        } catch (e: Exception) {
            log.warn(
                "Failed to create notification type={} for recipient={}: {}",
                type,
                recipientUserId,
                e.message,
            )
            false
        }
    }

    private data class CreateNotificationRequest(
        val recipientUserId: UUID,
        val type: String,
        val title: String,
        val body: String? = null,
        val payload: String = "{}",
        val dedupeKey: String? = null,
        val recipientEmail: String? = null,
    )
}
