package com.hiringapp.notification.cleanup

import com.hiringapp.notification.persistence.repository.NotificationRepository
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.context.annotation.Profile
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional
import java.time.Instant

@Component
@Profile("!openapi")
@ConditionalOnProperty(name = ["app.cleanup.enabled"], havingValue = "true", matchIfMissing = true)
class NotificationCleanupJob(
    private val notificationRepository: NotificationRepository,
    @param:Value("\${app.cleanup.read-retention-days:90}")
    private val readRetentionDays: Int,
    @param:Value("\${app.cleanup.unread-retention-days:365}")
    private val unreadRetentionDays: Int,
) {
    private val log = LoggerFactory.getLogger(javaClass)

    @Transactional
    @Scheduled(cron = "\${app.cleanup.cron:0 0 3 * * ?}")
    fun cleanupOldNotifications() {
        val now = Instant.now()
        val readCutoff = now.minusSeconds(readRetentionDays * 86400L)
        val unreadCutoff = now.minusSeconds(unreadRetentionDays * 86400L)

        val deletedRead = notificationRepository.deleteReadOlderThan(readCutoff)
        val deletedUnread = notificationRepository.deleteUnreadOlderThan(unreadCutoff)

        log.info(
            "Notification cleanup completed: deleted {} read notifications older than {} days, " +
                "deleted {} unread notifications older than {} days",
            deletedRead,
            readRetentionDays,
            deletedUnread,
            unreadRetentionDays,
        )
    }
}
