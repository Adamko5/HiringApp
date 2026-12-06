package com.hiringapp.matching.client

import com.hiringapp.shared.auth.RoleCode
import com.hiringapp.shared.auth.UserAccountStatus
import com.hiringapp.shared.auth.internal.InternalTokenHeaders
import com.hiringapp.shared.auth.internal.InternalTokenService
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component
import org.springframework.web.client.RestClient
import java.util.UUID

@Component
class MatchingNotificationClient(
    @Value("\${app.services.notification.base-url}") notificationServiceUrl: String,
    private val internalTokenService: InternalTokenService,
) {
    private val log = LoggerFactory.getLogger(javaClass)
    private val restClient = RestClient.builder().baseUrl("$notificationServiceUrl/api/internal/notification").build()

    fun send(
        actorUserId: UUID,
        actorEmail: String,
        recipientUserId: UUID,
        type: String,
        title: String,
        body: String? = null,
        payload: String = "{}",
        dedupeKey: String? = null,
    ) {
        val token = internalTokenService.createToken(actorUserId, actorEmail, actorEmail, setOf(RoleCode.EMPLOYER), UserAccountStatus.ACTIVE)
        try {
            restClient.post().uri("/notifications")
                .header(InternalTokenHeaders.INTERNAL_TOKEN, token)
                .body(mapOf("recipientUserId" to recipientUserId, "type" to type, "title" to title, "body" to body, "payload" to payload, "dedupeKey" to dedupeKey))
                .retrieve().toBodilessEntity()
        } catch (e: Exception) {
            log.warn("Notification failed type={} recipient={}: {}", type, recipientUserId, e.message)
        }
    }
}