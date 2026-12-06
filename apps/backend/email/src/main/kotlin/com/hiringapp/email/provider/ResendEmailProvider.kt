package com.hiringapp.email.provider

import com.resend.Resend
import com.resend.services.emails.model.CreateEmailOptions
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.stereotype.Component

@Component
@ConditionalOnProperty(name = ["app.email.provider"], havingValue = "resend", matchIfMissing = true)
class ResendEmailProvider(
    @Value("\${app.email.resend-api-key}") apiKey: String,
    @Value("\${app.email.from-address}") private val fromAddress: String,
    @Value("\${app.email.from-name}") private val fromName: String,
    @Value("\${app.email.dev-redirect:#{null}}") private val devRedirect: String?,
) : EmailProvider {

    private val resend = Resend(apiKey)
    private val log = LoggerFactory.getLogger(javaClass)

    override fun send(request: EmailProvider.SendRequest): EmailProvider.SendResult {
        val (effectiveTo, effectiveSubject) = if (devRedirect != null) {
            val prefixedSubject = "[DEV REDIRECT — originally to: ${request.to}] ${request.subject}"
            log.info("Dev redirect: sending email to {} instead of {}", devRedirect, request.to)
            devRedirect to prefixedSubject
        } else {
            request.to to request.subject
        }

        val optionsBuilder = CreateEmailOptions.builder()
            .from("$fromName <$fromAddress>")
            .to(listOf(effectiveTo!!))
            .subject(effectiveSubject!!)
            .html(request.htmlBody)
            .text(request.textBody)

        if (request.headers.isNotEmpty()) {
            optionsBuilder.headers(request.headers)
        }

        val options = optionsBuilder.build()

        return try {
            val response = resend.emails().send(options)
            log.info("Email sent via Resend to={} id={}", effectiveTo, response.id)
            EmailProvider.SendResult(
                providerMessageId = response.id,
                status = "queued",
            )
        } catch (e: Exception) {
            log.error("Resend send failed to={}", effectiveTo, e)
            throw EmailProviderException("Resend API error: ${e.message}", e)
        }
    }
}
