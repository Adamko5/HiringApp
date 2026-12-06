package com.hiringapp.candidate.controller.internal

import com.hiringapp.candidate.controller.request.internal.InitializeCandidateProfileRequest
import com.hiringapp.candidate.controller.response.internal.CandidateDiscoveryProfileResponse
import com.hiringapp.candidate.mapper.profile.CandidateDiscoveryMapper
import com.hiringapp.candidate.persistence.repository.profile.CandidateProfileRepository
import com.hiringapp.candidate.service.profile.CandidateProfileInitializationService
import jakarta.validation.Valid
import org.slf4j.LoggerFactory
import org.springframework.context.annotation.Lazy
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.util.UUID

/**
 * Internal endpoint for cross-service profile provisioning.
 *
 * Called by the auth service during registration to initialise a default
 * candidate profile.  NOT routed through the gateway.
 */
@RestController
@RequestMapping("/api/internal/candidate")
class CandidateInternalController(
    @param:Lazy
    private val candidateProfileRepository: CandidateProfileRepository,
    @param:Lazy
    private val candidateProfileInitializationService: CandidateProfileInitializationService,
    private val candidateDiscoveryMapper: CandidateDiscoveryMapper,
) {
    private val log = LoggerFactory.getLogger(javaClass)

    @PostMapping("/profile")
    fun initializeProfile(
        @Valid @RequestBody
        request: InitializeCandidateProfileRequest,
    ): ResponseEntity<Void> {
        log.info("Received internal provisioning request for userId={}, displayName={}", request.userId, request.displayName)

        val alreadyExists = candidateProfileRepository.findById(request.userId).isPresent
        if (alreadyExists) {
            log.warn("Profile already exists for userId={}, returning 409", request.userId)
            return ResponseEntity.status(HttpStatus.CONFLICT).build()
        }

        log.info("Initializing candidate profile for userId={}", request.userId)
        candidateProfileInitializationService.initializeProfile(
            userId = request.userId,
            displayName = request.displayName,
        )

        log.info("Candidate profile provisioning succeeded for userId={}", request.userId)
        return ResponseEntity.noContent().build()
    }

    @GetMapping("/discovery/profiles")
    fun listDiscoveryProfiles(): List<CandidateDiscoveryProfileResponse> =
        candidateProfileRepository
            .findDiscoverableProfiles()
            .map(candidateDiscoveryMapper::toResponse)

    @GetMapping("/discovery/profiles/count")
    fun countDiscoveryProfiles(): CandidateDiscoveryProfileCountResponse =
        CandidateDiscoveryProfileCountResponse(
            count = candidateProfileRepository.countDiscoverableProfiles(),
        )

    @GetMapping("/discovery/profiles/{candidateUserId}")
    fun readDiscoveryProfile(
        @PathVariable candidateUserId: UUID,
    ): ResponseEntity<CandidateDiscoveryProfileResponse> {
        val profile =
            candidateProfileRepository.findDiscoverableProfileByUserId(candidateUserId)
                ?: return ResponseEntity.notFound().build()
        return ResponseEntity.ok(candidateDiscoveryMapper.toResponse(profile))
    }
}

data class CandidateDiscoveryProfileCountResponse(
    val count: Long,
)
