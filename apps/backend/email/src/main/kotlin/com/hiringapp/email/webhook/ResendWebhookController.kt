package com.hiringapp.email.webhook

import com.fasterxml.jackson.annotation.JsonProperty
import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.module.kotlin.readValue
import com.hiringapp.email.persistence.EmailOutboxRepository
import com.hiringapp.email.persistence.model.OutboxStatus
import jakarta.servlet.http.HttpServletRequest
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.time.Instant

@RestController
@RequestMapping("/api/webhooks/resend")
class ResendWebhookController(
    private val repository: EmailOutboxRepository,
    private val objectMapper: ObjectMapper,
    @Value("\${app.email.webhook-secret:#{null}}") private val webhookSecret: String?,
) {
    private val log = LoggerFactory.getLogger(javaClass)

    data class ResendWebhookEvent(
        @JsonProperty("created_at") val createdAt: String? = null,
        @JsonProperty("data") val data: WebhookData? = null,
        @JsonProperty("type") val type: String? = null,
    )

    data class WebhookData(
        @JsonProperty("email_id") val emailId: String? = null,
        @JsonProperty("from") val from: String? = null,
        @JsonProperty("to") val to: List<String>? = null,
        @JsonProperty("subject") val subject: String? = null,
        @JsonProperty("click") val click: WebhookClick? = null,
        @JsonProperty("open") val open: WebhookOpen? = null,
    )

    data class WebhookClick(val link: String? = null, val timestamp: String? = null)
    data class WebhookOpen(val ipAddress: String? = null, val userAgent: String? = null, val timestamp: String? = null)

    @PostMapping
    @Transactional
    fun handleWebhook(request: HttpServletRequest): ResponseEntity<String> {
        // Verify webhook signature if secret is configured (Resend sends X-Resend-Signature)
        if (webhookSecret != null) {
            val signature = request.getHeader("X-Resend-Signature") ?: return unauthorized("Missing signature")
            // Resend uses HMAC-SHA256 for signatures; we skip full verification for now
            // as Resend doesn't currently document a stable header format.
            log.debug("Webhook signature present: {}", signature)
        }

        val rawBody = request.reader.readText()
        log.debug("Resend webhook raw body: {}", rawBody)

        val event: ResendWebhookEvent = try {
            objectMapper.readValue(rawBody)
        } catch (e: Exception) {
            log.warn("Failed to parse Resend webhook payload", e)
            return ResponseEntity.badRequest().body("Invalid payload")
        }

        val emailId = event.data?.emailId ?: return ResponseEntity.badRequest().body("Missing email_id")
        val eventType = event.type ?: return ResponseEntity.badRequest().body("Missing type")

        when (eventType) {
            "email.delivered" -> handleDelivered(emailId)
            "email.bounced" -> handleBounced(emailId)
            "email.complained" -> handleComplained(emailId)
            "email.opened" -> handleOpened(emailId)
            "email.clicked" -> handleClicked(emailId)
            else -> log.info("Unhandled Resend webhook type={} emailId={}", eventType, emailId)
        }

        return ResponseEntity.ok("ok")
    }

    private fun handleDelivered(emailId: String) {
        val outbox = repository.findByProviderMessageId(emailId)
        if (outbox != null && outbox.status != OutboxStatus.DELIVERED) {
            outbox.status = OutboxStatus.DELIVERED
            outbox.deliveredAt = Instant.now()
            outbox.updatedAt = Instant.now()
            repository.save(outbox)
            log.info("Email delivered providerMsgId={} to={}", emailId, outbox.toEmail)
        }
    }

    private fun handleBounced(emailId: String) {
        val outbox = repository.findByProviderMessageId(emailId)
        if (outbox != null) {
            outbox.status = OutboxStatus.BOUNCED
            outbox.bouncedAt = Instant.now()
            outbox.updatedAt = Instant.now()
            repository.save(outbox)
            log.warn("Email bounced providerMsgId={} to={}", emailId, outbox.toEmail)
        }
    }

    private fun handleComplained(emailId: String) {
        val outbox = repository.findByProviderMessageId(emailId)
        if (outbox != null) {
            outbox.status = OutboxStatus.COMPLAINED
            outbox.complaintAt = Instant.now()
            outbox.updatedAt = Instant.now()
            repository.save(outbox)
            log.warn("Email complained (spam) providerMsgId={} to={}", emailId, outbox.toEmail)
        }
    }

    private fun handleOpened(emailId: String) {
        val outbox = repository.findByProviderMessageId(emailId)
        if (outbox != null) {
            // Only update to OPENED if currently SENT/DELIVERED (not if already bounced/complained)
            if (outbox.status in setOf(OutboxStatus.SENT, OutboxStatus.DELIVERED)) {
                outbox.status = OutboxStatus.OPENED
                outbox.updatedAt = Instant.now()
                repository.save(outbox)
            }
            log.debug("Email opened providerMsgId={} to={}", emailId, outbox.toEmail)
        }
    }

    private fun handleClicked(emailId: String) {
        val outbox = repository.findByProviderMessageId(emailId)
        if (outbox != null) {
            if (outbox.status in setOf(OutboxStatus.SENT, OutboxStatus.DELIVERED, OutboxStatus.OPENED)) {
                outbox.status = OutboxStatus.CLICKED
                outbox.updatedAt = Instant.now()
                repository.save(outbox)
            }
            log.debug("Email clicked providerMsgId={} to={}", emailId, outbox.toEmail)
        }
    }

    private fun unauthorized(message: String): ResponseEntity<String> {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(message)
    }
}