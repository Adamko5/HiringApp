package com.hiringapp.email.service

import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.module.kotlin.readValue
import com.hiringapp.email.persistence.EmailOutboxRepository
import com.hiringapp.email.persistence.model.EmailCategory
import com.hiringapp.email.persistence.model.EmailOutbox
import com.hiringapp.email.persistence.model.OutboxStatus
import com.hiringapp.email.provider.EmailProvider
import com.hiringapp.email.provider.EmailProviderException
import com.hiringapp.email.template.EmailTemplateRenderer
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.data.domain.PageRequest
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Instant
import java.util.UUID

@Service
class EmailOutboxService(
    private val repository: EmailOutboxRepository,
    private val emailProvider: EmailProvider,
    private val templateRenderer: EmailTemplateRenderer,
    private val objectMapper: ObjectMapper,
    private val hmacTokenService: HmacTokenService,
    @Value("\${app.email.public-base-url}") private val publicBaseUrl: String,
) {
    private val log = LoggerFactory.getLogger(javaClass)

    data class EmailRequest(
        val to: String,
        val toUserId: UUID? = null,
        val templateName: String,
        val templateVariables: Map<String, Any> = emptyMap(),
        val dedupeKey: String? = null,
        val category: EmailCategory = EmailCategory.TRANSACTIONAL,
    )

    @Transactional
    fun enqueue(request: EmailRequest): EmailOutbox {
        // Deduplication check
        if (request.dedupeKey != null) {
            val existing = repository.findByDedupeKey(request.dedupeKey)
            if (existing.any { it.status !in setOf(OutboxStatus.FAILED, OutboxStatus.BOUNCED, OutboxStatus.COMPLAINED) }) {
                log.info("Skipping duplicate email dedupeKey={}", request.dedupeKey)
                return existing.first()
            }
        }

        // Inject unsubscribe URL for NOTIFICATION emails if we have the user ID
        val enrichedVariables = request.templateVariables.toMutableMap()
        if (request.category == EmailCategory.NOTIFICATION && request.toUserId != null) {
            val token = hmacTokenService.createUnsubscribeToken(request.toUserId)
            enrichedVariables["unsubscribeUrl"] = "$publicBaseUrl/api/email/unsubscribe?token=$token"
        }

        val rendered = templateRenderer.render(request.templateName, enrichedVariables)
        val outbox = EmailOutbox(
            toEmail = request.to,
            toUserId = request.toUserId,
            emailCategory = request.category,
            subject = rendered.subject,
            templateName = request.templateName,
            templateVariables = objectMapper.writeValueAsString(enrichedVariables),
            htmlBody = rendered.htmlBody,
            textBody = rendered.textBody,
            dedupeKey = request.dedupeKey,
        )
        log.info("Enqueued email to={} template={}", request.to, request.templateName)
        return repository.save(outbox)
    }

    @Transactional
    fun processBatch(batchSize: Int = 10): Int {
        val pending = repository.findPendingBatch(OutboxStatus.PENDING, PageRequest.of(0, batchSize))
        if (pending.isEmpty()) return 0

        var sent = 0
        for (outbox in pending) {
            try {
                outbox.status = OutboxStatus.SENDING
                repository.save(outbox)

                // Use the snapshot captured at enqueue time; templates may have changed since.
                val htmlBody = outbox.htmlBody
                    ?: templateRenderer.render(outbox.templateName, objectMapper.readValue(outbox.templateVariables)).htmlBody
                val textBody = outbox.textBody

                // Build List-Unsubscribe headers for NOTIFICATION emails
                val headers = mutableMapOf<String, String>()
                val userId = outbox.toUserId
                if (outbox.emailCategory == EmailCategory.NOTIFICATION && userId != null) {
                    val token = hmacTokenService.createUnsubscribeToken(userId)
                    val unsubscribeUrl = "$publicBaseUrl/api/email/unsubscribe?token=$token"
                    headers["List-Unsubscribe"] = "<$unsubscribeUrl>"
                    headers["List-Unsubscribe-Post"] = "List-Unsubscribe=One-Click"
                }

                val result = emailProvider.send(
                    EmailProvider.SendRequest(
                        to = outbox.toEmail,
                        subject = outbox.subject,
                        htmlBody = htmlBody,
                        textBody = textBody,
                        headers = headers,
                    )
                )

                outbox.status = OutboxStatus.SENT
                outbox.providerMessageId = result.providerMessageId
                outbox.sentAt = Instant.now()
                outbox.retryCount = (outbox.retryCount ?: 0) + 1
                outbox.lastError = null
                outbox.updatedAt = Instant.now()
                repository.save(outbox)
                sent++
            } catch (e: EmailProviderException) {
                handleSendFailure(outbox, e)
            } catch (e: Exception) {
                log.error("Unexpected error sending email id={}", outbox.id, e)
                handleSendFailure(outbox, e)
            }
        }
        return sent
    }

    private fun handleSendFailure(outbox: EmailOutbox, e: Exception) {
        outbox.retryCount = (outbox.retryCount ?: 0) + 1
        outbox.lastError = e.message?.take(500)
        outbox.updatedAt = Instant.now()

        val maxRetries = 3
        if (outbox.retryCount >= maxRetries) {
            outbox.status = OutboxStatus.FAILED
            log.warn("Email permanently failed id={} to={} retries={}", outbox.id, outbox.toEmail, outbox.retryCount)
        } else {
            outbox.status = OutboxStatus.PENDING
            log.info("Email will retry id={} to={} retryCount={}", outbox.id, outbox.toEmail, outbox.retryCount)
        }
        repository.save(outbox)
    }
}