package com.hiringapp.candidate.controller.profile

import com.hiringapp.candidate.controller.openapi.CandidateProfileDeleteProblemResponses
import com.hiringapp.candidate.controller.openapi.CandidateProfileReadProblemResponses
import com.hiringapp.candidate.controller.openapi.CandidateProfileUpdateProblemResponses
import com.hiringapp.candidate.controller.openapi.CurrentCandidateProfileSuccessResponse
import com.hiringapp.candidate.controller.openapi.UpdatedCandidateProfileSuccessResponse
import com.hiringapp.candidate.controller.request.profile.UpdateCandidateProfileRequest
import com.hiringapp.candidate.controller.response.profile.CandidateProfileResponse
import com.hiringapp.candidate.mapper.profile.CandidateProfileHttpMapper
import com.hiringapp.candidate.service.profile.CandidateProfileService
import com.hiringapp.shared.auth.AuthenticatedUserPrincipal
import com.hiringapp.shared.web.openapi.HiringAppOpenApiFactory
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springframework.context.annotation.Lazy
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/candidate")
@Tag(name = "Candidate profile", description = "Current candidate profile management endpoints.")
class CandidateProfileController(
    @param:Lazy
    private val candidateProfileService: CandidateProfileService,
    private val candidateProfileHttpMapper: CandidateProfileHttpMapper,
) {
    @GetMapping("/me")
    @Operation(
        summary = "Get the current candidate profile",
        description = "Returns the candidate profile for the current authenticated candidate.",
        security = [SecurityRequirement(name = HiringAppOpenApiFactory.SESSION_COOKIE_SECURITY_SCHEME)],
    )
    @CurrentCandidateProfileSuccessResponse
    @CandidateProfileReadProblemResponses
    fun me(
        @AuthenticationPrincipal
        principal: AuthenticatedUserPrincipal,
    ): CandidateProfileResponse =
        candidateProfileService
            .readCurrentCandidateProfile(candidateProfileHttpMapper.toAccountContext(principal))
            .let(candidateProfileHttpMapper::toResponse)

    @PutMapping("/me")
    @Operation(
        summary = "Update the current candidate profile",
        description = "Replaces the editable candidate profile aggregate for the current authenticated candidate.",
        security = [SecurityRequirement(name = HiringAppOpenApiFactory.SESSION_COOKIE_SECURITY_SCHEME)],
    )
    @UpdatedCandidateProfileSuccessResponse
    @CandidateProfileUpdateProblemResponses
    fun updateMe(
        @AuthenticationPrincipal
        principal: AuthenticatedUserPrincipal,
        @Valid @RequestBody
        request: UpdateCandidateProfileRequest,
    ): CandidateProfileResponse =
        candidateProfileService
            .updateCurrentCandidateProfile(
                accountContext = candidateProfileHttpMapper.toAccountContext(principal),
                command = candidateProfileHttpMapper.toCommand(request),
            ).let(candidateProfileHttpMapper::toResponse)

    @DeleteMapping("/me")
    @Operation(
        summary = "Deactivate the current candidate profile",
        description = "Marks the candidate profile as deactivated for the current authenticated candidate.",
        security = [SecurityRequirement(name = HiringAppOpenApiFactory.SESSION_COOKIE_SECURITY_SCHEME)],
    )
    @CandidateProfileDeleteProblemResponses
    fun deleteMe(
        @AuthenticationPrincipal
        principal: AuthenticatedUserPrincipal,
    ): ResponseEntity<Void> {
        candidateProfileService.deactivateCurrentCandidateProfile(
            candidateProfileHttpMapper.toAccountContext(principal),
        )

        return ResponseEntity.noContent().build()
    }
}
