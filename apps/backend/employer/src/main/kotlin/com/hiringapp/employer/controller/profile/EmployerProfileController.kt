package com.hiringapp.employer.controller.profile

import com.hiringapp.employer.controller.openapi.CurrentEmployerProfileSuccessResponse
import com.hiringapp.employer.controller.openapi.EmployerProfileDeleteProblemResponses
import com.hiringapp.employer.controller.openapi.EmployerProfileReadProblemResponses
import com.hiringapp.employer.controller.openapi.EmployerProfileUpdateProblemResponses
import com.hiringapp.employer.controller.openapi.UpdatedEmployerProfileSuccessResponse
import com.hiringapp.employer.controller.request.profile.UpdateEmployerProfileRequest
import com.hiringapp.employer.controller.response.profile.EmployerProfileResponse
import com.hiringapp.employer.mapper.profile.EmployerProfileHttpMapper
import com.hiringapp.employer.service.profile.EmployerProfileService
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
@RequestMapping("/api/employer")
@Tag(name = "Employer profile", description = "Current employer profile management endpoints.")
class EmployerProfileController(
    @param:Lazy
    private val employerProfileService: EmployerProfileService,
    private val employerProfileHttpMapper: EmployerProfileHttpMapper,
) {
    @GetMapping("/me")
    @Operation(
        summary = "Get the current employer profile",
        description = "Returns the employer profile for the current authenticated employer.",
        security = [SecurityRequirement(name = HiringAppOpenApiFactory.SESSION_COOKIE_SECURITY_SCHEME)],
    )
    @CurrentEmployerProfileSuccessResponse
    @EmployerProfileReadProblemResponses
    fun me(
        @AuthenticationPrincipal
        principal: AuthenticatedUserPrincipal,
    ): EmployerProfileResponse =
        employerProfileService
            .readCurrentEmployerProfile(employerProfileHttpMapper.toAccountContext(principal))
            .let(employerProfileHttpMapper::toResponse)

    @PutMapping("/me")
    @Operation(
        summary = "Update the current employer profile",
        description = "Replaces the editable employer profile aggregate for the current authenticated employer.",
        security = [SecurityRequirement(name = HiringAppOpenApiFactory.SESSION_COOKIE_SECURITY_SCHEME)],
    )
    @UpdatedEmployerProfileSuccessResponse
    @EmployerProfileUpdateProblemResponses
    fun updateMe(
        @AuthenticationPrincipal
        principal: AuthenticatedUserPrincipal,
        @Valid @RequestBody
        request: UpdateEmployerProfileRequest,
    ): EmployerProfileResponse =
        employerProfileService
            .updateCurrentEmployerProfile(
                accountContext = employerProfileHttpMapper.toAccountContext(principal),
                command = employerProfileHttpMapper.toCommand(request),
            ).let(employerProfileHttpMapper::toResponse)

    @DeleteMapping("/me")
    @Operation(
        summary = "Deactivate the current employer profile",
        description = "Marks the employer profile as deactivated for the current authenticated employer.",
        security = [SecurityRequirement(name = HiringAppOpenApiFactory.SESSION_COOKIE_SECURITY_SCHEME)],
    )
    @EmployerProfileDeleteProblemResponses
    fun deleteMe(
        @AuthenticationPrincipal
        principal: AuthenticatedUserPrincipal,
    ): ResponseEntity<Void> {
        employerProfileService.deactivateCurrentEmployerProfile(
            employerProfileHttpMapper.toAccountContext(principal),
        )

        return ResponseEntity.noContent().build()
    }
}
