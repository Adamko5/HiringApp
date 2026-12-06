package com.hiringapp.email.worker

import com.hiringapp.email.service.EmailOutboxService
import org.slf4j.LoggerFactory
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component

@Component
class EmailOutboxWorker(
    private val emailOutboxService: EmailOutboxService,
) {
    private val log = LoggerFactory.getLogger(javaClass)

    @Scheduled(fixedDelayString = "\${app.worker.interval-ms:5000}")
    fun processOutbox() {
        try {
            val sent = emailOutboxService.processBatch(10)
            if (sent > 0) {
                log.info("Outbox worker sent {} emails", sent)
            }
        } catch (e: Exception) {
            log.error("Outbox worker cycle failed", e)
        }
    }
}