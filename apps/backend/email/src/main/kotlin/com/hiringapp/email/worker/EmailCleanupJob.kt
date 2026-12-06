package com.hiringapp.email.worker

import com.hiringapp.email.persistence.EmailOutboxRepository
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component
import java.time.Instant
import java.time.temporal.ChronoUnit

@Component
class EmailCleanupJob(
    private val repository: EmailOutboxRepository,
    @Value("\${app.cleanup.retention-days:90}") private val retentionDays: Long,
) {
    private val log = LoggerFactory.getLogger(javaClass)

    @Scheduled(cron = "\${app.cleanup.cron:0 0 4 * * ?}")
    fun cleanupOldRecords() {
        val cutoff = Instant.now().minus(retentionDays, ChronoUnit.DAYS)
        val old = repository.findDeliveredBefore(cutoff)
        if (old.isNotEmpty()) {
            repository.deleteAll(old)
            log.info("Cleanup removed {} old email outbox records older than {} days", old.size, retentionDays)
        }
    }
}
