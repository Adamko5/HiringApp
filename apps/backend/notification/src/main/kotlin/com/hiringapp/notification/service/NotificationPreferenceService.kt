package com.hiringapp.notification.service

import com.hiringapp.notification.persistence.model.NotificationChannel
import com.hiringapp.notification.persistence.model.NotificationPreferenceDbo
import com.hiringapp.notification.persistence.model.NotificationType
import com.hiringapp.notification.persistence.repository.NotificationPreferenceRepository
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Instant
import java.util.UUID

@Service
class NotificationPreferenceService(
    private val notificationPreferenceRepository: NotificationPreferenceRepository,
) {
    private val log = LoggerFactory.getLogger(javaClass)

    @Transactional
    fun disableAllEmailPreferences(userId: UUID): Int {
        val existing = notificationPreferenceRepository.findByUserId(userId)
        var disabled = 0

        for (pref in existing) {
            if (pref.channel == NotificationChannel.EMAIL.channel && pref.enabled) {
                val disabledPref = NotificationPreferenceDbo(
                    userId = pref.userId,
                    notificationType = pref.notificationType,
                    channel = pref.channel,
                    enabled = false,
                    updatedAt = Instant.now(),
                )
                notificationPreferenceRepository.save(disabledPref)
                disabled++
            }
        }

        // Also ensure all known notification types have an explicit EMAIL=false preference
        val allTypes = NotificationType.entries.map { it.type }
        val existingKeys = existing.map { "${it.notificationType}:${it.channel}" }.toSet()

        for (type in allTypes) {
            val key = "$type:${NotificationChannel.EMAIL.channel}"
            if (key !in existingKeys) {
                notificationPreferenceRepository.save(
                    NotificationPreferenceDbo(
                        userId = userId,
                        notificationType = type,
                        channel = NotificationChannel.EMAIL.channel,
                        enabled = false,
                        updatedAt = Instant.now(),
                    )
                )
                disabled++
            }
        }

        log.info("Disabled EMAIL for {} notification types for userId={}", disabled, userId)
        return disabled
    }
}