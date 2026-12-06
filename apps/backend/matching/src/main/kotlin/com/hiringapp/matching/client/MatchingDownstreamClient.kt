package com.hiringapp.matching.client

import com.hiringapp.shared.auth.AuthenticatedUserPrincipal
import com.hiringapp.shared.auth.internal.InternalTokenHeaders
import com.hiringapp.shared.auth.internal.InternalTokenService
import org.springframework.beans.factory.annotation.Value
import org.springframework.core.ParameterizedTypeReference
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Component
import org.springframework.web.client.RestClient
import org.springframework.web.client.RestClientResponseException
import java.util.UUID

@Component
class MatchingDownstreamClient(
    @param:Value("\${app.services.candidate.base-url}")
    private val candidateBaseUrl: String,
    @param:Value("\${app.services.employer.base-url}")
    private val employerBaseUrl: String,
    private val internalTokenService: InternalTokenService,
    restClientBuilder: RestClient.Builder,
) {
    private val restClient = restClientBuilder.build()

    fun readEmployerContext(principal: AuthenticatedUserPrincipal): EmployerMatchingContextResponse =
        restClient
            .get()
            .uri("$employerBaseUrl/api/internal/employer/context/me")
            .header(InternalTokenHeaders.INTERNAL_TOKEN, principal.toInternalToken())
            .retrieve()
            .body(EmployerMatchingContextResponse::class.java)
            ?: error("Employer context response was empty")

    fun readJobContext(
        principal: AuthenticatedUserPrincipal,
        jobId: UUID,
    ): EmployerJobMatchingContextResponse =
        restClient
            .get()
            .uri("$employerBaseUrl/api/internal/employer/jobs/$jobId/matching-context")
            .header(InternalTokenHeaders.INTERNAL_TOKEN, principal.toInternalToken())
            .retrieve()
            .body(EmployerJobMatchingContextResponse::class.java)
            ?: error("Employer job context response was empty")

    fun listCandidates(principal: AuthenticatedUserPrincipal): List<CandidateDiscoveryProfileResponse> =
        restClient
            .get()
            .uri("$candidateBaseUrl/api/internal/candidate/discovery/profiles")
            .header(InternalTokenHeaders.INTERNAL_TOKEN, principal.toInternalToken())
            .retrieve()
            .body(object : ParameterizedTypeReference<List<CandidateDiscoveryProfileResponse>>() {})
            ?: emptyList()

    fun countCandidates(principal: AuthenticatedUserPrincipal): Long =
        restClient
            .get()
            .uri("$candidateBaseUrl/api/internal/candidate/discovery/profiles/count")
            .header(InternalTokenHeaders.INTERNAL_TOKEN, principal.toInternalToken())
            .retrieve()
            .body(CandidateDiscoveryProfileCountResponse::class.java)
            ?.count
            ?: 0

    fun readCandidate(
        principal: AuthenticatedUserPrincipal,
        candidateUserId: UUID,
    ): CandidateDiscoveryProfileResponse? {
        try {
            return restClient
                .get()
                .uri("$candidateBaseUrl/api/internal/candidate/discovery/profiles/$candidateUserId")
                .header(InternalTokenHeaders.INTERNAL_TOKEN, principal.toInternalToken())
                .retrieve()
                .body(CandidateDiscoveryProfileResponse::class.java)
        } catch (exception: RestClientResponseException) {
            if (exception.statusCode == HttpStatus.NOT_FOUND) return null
            throw exception
        }
    }

    private fun AuthenticatedUserPrincipal.toInternalToken(): String =
        internalTokenService.createToken(
            userId = userId,
            email = email,
            displayName = displayName,
            roles = roles,
            status = status,
        )
}
