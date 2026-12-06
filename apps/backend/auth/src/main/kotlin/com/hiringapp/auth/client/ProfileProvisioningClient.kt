package com.hiringapp.auth.client

import com.hiringapp.shared.auth.RoleCode
import com.hiringapp.shared.auth.UserAccountStatus
import com.hiringapp.shared.auth.internal.InternalTokenHeaders
import com.hiringapp.shared.auth.internal.InternalTokenService
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component
import org.springframework.web.client.RestClient
import java.util.UUID

/**
 * Creates initial profile records in downstream services after a new user registers.
 *
 * The client authenticates itself to the target service using a short-lived
 * HMAC-signed internal token so the downstream service can trust the request.
 */
@Component
class ProfileProvisioningClient(
    @param:Value("\${app.services.candidate.base-url}")
    private val candidateBaseUrl: String,
    @param:Value("\${app.services.employer.base-url}")
    private val employerBaseUrl: String,
    private val internalTokenService: InternalTokenService,
    restClientBuilder: RestClient.Builder,
) {
    private val log = LoggerFactory.getLogger(javaClass)

    private val restClient: RestClient = restClientBuilder.build()

    /**
     * Creates an initial profile for a newly registered user in the appropriate
     * downstream service.  Logs and swallows failures so that a provisioning
     * error does not prevent the user from logging in — the profile can be
     * completed later.
     */
    fun provisionProfile(
        userId: UUID,
        displayName: String,
        role: RoleCode,
    ) {
        when (role) {
            RoleCode.CANDIDATE -> provisionCandidateProfile(userId, displayName)
            RoleCode.EMPLOYER -> provisionEmployerProfile(userId, displayName)
            else -> log.warn("No profile provisioning implemented for role={}", role)
        }
    }

    private fun provisionCandidateProfile(
        userId: UUID,
        displayName: String,
    ) {
        log.info("Provisioning candidate profile for userId={}, candidateBaseUrl={}", userId, candidateBaseUrl)
        val token = createProvisioningToken(userId, displayName, RoleCode.CANDIDATE)
        log.debug("Provisioning token (first 50 chars): {}", token.take(50))

        try {
            val response =
                restClient
                    .post()
                    .uri("$candidateBaseUrl/api/internal/candidate/profile")
                    .header(InternalTokenHeaders.INTERNAL_TOKEN, token)
                    .body(InitializeProfileRequest(userId, displayName))
                    .retrieve()
                    .toBodilessEntity()
            log.info("Candidate profile provisioned successfully for userId={}, statusCode={}", userId, response.statusCode)
        } catch (e: Exception) {
            log.error(
                "Failed to provision candidate profile for userId={}, targetUrl={}/api/internal/candidate/profile",
                userId,
                candidateBaseUrl,
                e,
            )
        }
    }

    private fun provisionEmployerProfile(
        userId: UUID,
        displayName: String,
    ) {
        log.info("Provisioning employer profile for userId={}", userId)
        val token = createProvisioningToken(userId, displayName, RoleCode.EMPLOYER)

        try {
            restClient
                .post()
                .uri("$employerBaseUrl/api/internal/employer/profile")
                .header(InternalTokenHeaders.INTERNAL_TOKEN, token)
                .body(InitializeProfileRequest(userId, displayName))
                .retrieve()
                .toBodilessEntity()
            log.info("Employer profile provisioned successfully for userId={}", userId)
        } catch (e: Exception) {
            log.error("Failed to provision employer profile for userId={}", userId, e)
        }
    }

    /**
     * Creates a short-lived internal token that authorises the provisioning request.
     * The auth service creates a token for itself — the user info in the token
     * identifies the provisioning system itself, not the newly registered user.
     */
    private fun createProvisioningToken(
        userId: UUID,
        displayName: String,
        role: RoleCode,
    ): String =
        internalTokenService.createToken(
            userId = userId,
            email = "system@hiringapp.internal",
            displayName = "System (Profile Provisioning)",
            roles = setOf(role),
            status = UserAccountStatus.ACTIVE,
        )
}

private data class InitializeProfileRequest(
    val userId: UUID,
    val displayName: String,
)
