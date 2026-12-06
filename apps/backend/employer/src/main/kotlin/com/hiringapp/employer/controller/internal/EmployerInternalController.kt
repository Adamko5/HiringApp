package com.hiringapp.employer.controller.internal

import com.hiringapp.employer.controller.request.internal.InitializeEmployerProfileRequest
import com.hiringapp.employer.controller.response.internal.EmployerJobMatchingContextResponse
import com.hiringapp.employer.controller.response.internal.EmployerMatchingContextResponse
import com.hiringapp.employer.persistence.repository.profile.EmployerProfileRepository
import com.hiringapp.employer.service.job.EmployerMatchingContextService
import com.hiringapp.employer.service.profile.EmployerProfileInitializationService
import com.hiringapp.shared.auth.AuthenticatedUserPrincipal
import jakarta.validation.Valid
import org.springframework.context.annotation.Lazy
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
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
 * employer profile.  NOT routed through the gateway.
 */
@RestController
@RequestMapping("/api/internal/employer")
class EmployerInternalController(
    @param:Lazy
    private val employerProfileRepository: EmployerProfileRepository,
    @param:Lazy
    private val employerProfileInitializationService: EmployerProfileInitializationService,
    @param:Lazy
    private val employerMatchingContextService: EmployerMatchingContextService,
) {
    @PostMapping("/profile")
    fun initializeProfile(
        @Valid @RequestBody
        request: InitializeEmployerProfileRequest,
    ): ResponseEntity<Void> {
        val alreadyExists = employerProfileRepository.findById(request.userId).isPresent
        if (alreadyExists) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build()
        }

        employerProfileInitializationService.initializeProfile(
            userId = request.userId,
            displayName = request.displayName,
        )

        return ResponseEntity.noContent().build()
    }

    @GetMapping("/context/me")
    fun readMatchingContext(
        @AuthenticationPrincipal principal: AuthenticatedUserPrincipal,
    ): EmployerMatchingContextResponse = employerMatchingContextService.readContext(principal.userId)

    @GetMapping("/jobs/{jobId}/matching-context")
    fun readJobMatchingContext(
        @AuthenticationPrincipal principal: AuthenticatedUserPrincipal,
        @PathVariable jobId: UUID,
    ): EmployerJobMatchingContextResponse = employerMatchingContextService.readJobMatchingContext(principal.userId, jobId)
}
