package com.hiringapp.notification.service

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
class EmailInternalClient(
    @Value("\${app.services.email.base-url}") emailServiceUrl: String,
    private val internalTokenService: InternalTokenService,
) {
    private val log = LoggerFactory.getLogger(javaClass)

    private val restClient: RestClient =
        RestClient
            .builder()
            .baseUrl("$emailServiceUrl/api/internal/email")
            .build()

    fun sendTemplate(
        to: String,
        toUserId: UUID? = null,
        templateName: String,
        templateVariables: Map<String, Any> = emptyMap(),
        dedupeKey: String? = null,
        category: String = "NOTIFICATION",
    ): Boolean {
        val internalToken =
            internalTokenService.createToken(
                userId = toUserId ?: UUID.randomUUID(),
                email = to,
                displayName = to,
                roles = setOf(RoleCode.CANDIDATE),
                status = UserAccountStatus.ACTIVE,
            )

        return try {
            val response =
                restClient
                    .post()
                    .uri("/send")
                    .header(InternalTokenHeaders.INTERNAL_TOKEN, internalToken)
                    .body(
                        SendEmailRequest(
                            to = to,
                            toUserId = toUserId,
                            templateName = templateName,
                            templateVariables = templateVariables,
                            dedupeKey = dedupeKey,
                            category = category,
                        ),
                    ).retrieve()
                    .toBodilessEntity()

            log.info(
                "Enqueued notification email template={} to={} status={}",
                templateName,
                to,
                response.statusCode,
            )
            true
        } catch (e: Exception) {
            log.warn(
                "Failed to enqueue notification email template={} to={}: {}",
                templateName,
                to,
                e.message,
            )
            false
        }
    }

    private data class SendEmailRequest(
        val to: String,
        val toUserId: UUID? = null,
        val templateName: String,
        val templateVariables: Map<String, Any> = emptyMap(),
        val dedupeKey: String? = null,
        val category: String = "TRANSACTIONAL",
    )
}