package com.hiringapp.email.service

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

    private val restClient = RestClient.builder()
        .baseUrl("$notificationServiceUrl/api/internal/notification")
        .build()

    fun disableEmailPreferences(userId: UUID): Boolean {
        val internalToken = internalTokenService.createToken(
            userId = userId,
            email = "unsubscribe@internal",
            displayName = "Unsubscribe",
            roles = setOf(RoleCode.CANDIDATE),
            status = UserAccountStatus.ACTIVE,
        )

        return try {
            val response = restClient.post()
                .uri("/preferences/{userId}/unsubscribe-email", userId)
                .header(InternalTokenHeaders.INTERNAL_TOKEN, internalToken)
                .retrieve()
                .toBodilessEntity()

            log.info("Disabled email preferences for userId={} status={}", userId, response.statusCode)
            true
        } catch (e: Exception) {
            log.warn("Failed to disable email preferences for userId={}: {}", userId, e.message)
            false
        }
    }
}