package com.hiringapp.matching.controller

import com.hiringapp.matching.service.CandidateDetail
import com.hiringapp.matching.service.CandidateSearchFilters
import com.hiringapp.matching.service.CandidateSearchResultPage
import com.hiringapp.matching.service.EmployerDashboard
import com.hiringapp.matching.service.EmployerDashboardService
import com.hiringapp.shared.auth.AuthenticatedUserPrincipal
import org.springframework.context.annotation.Lazy
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import java.util.UUID

@RestController
@RequestMapping("/api/matching/employer")
class EmployerDashboardController(
    @param:Lazy
    private val employerDashboardService: EmployerDashboardService,
) {
    @GetMapping("/dashboard")
    fun dashboard(
        @AuthenticationPrincipal principal: AuthenticatedUserPrincipal,
    ): EmployerDashboard = employerDashboardService.readDashboard(principal)

    @GetMapping("/jobs/{jobId}/candidates")
    fun candidates(
        @AuthenticationPrincipal principal: AuthenticatedUserPrincipal,
        @PathVariable jobId: UUID,
        @RequestParam(required = false) query: String?,
        @RequestParam(required = false) skillIds: List<UUID>?,
        @RequestParam(required = false) availabilityStatus: String?,
        @RequestParam(required = false) countryCode: String?,
        @RequestParam(required = false) minimumYearsOfExperience: Int?,
        @RequestParam(defaultValue = "false") savedOnly: Boolean,
        @RequestParam(defaultValue = "24") limit: Int,
        @RequestParam(defaultValue = "0") offset: Int,
    ): CandidateSearchResultPage =
        employerDashboardService.listCandidates(
            principal = principal,
            jobId = jobId,
            filters =
                CandidateSearchFilters(
                    query = query,
                    skillIds = skillIds?.toSet().orEmpty(),
                    availabilityStatus = availabilityStatus,
                    countryCode = countryCode,
                    minimumYearsOfExperience = minimumYearsOfExperience,
                    savedOnly = savedOnly,
                    limit = limit.coerceIn(1, 100),
                    offset = offset.coerceAtLeast(0),
                ),
        )

    @GetMapping("/jobs/{jobId}/candidates/{candidateUserId}")
    fun candidate(
        @AuthenticationPrincipal principal: AuthenticatedUserPrincipal,
        @PathVariable jobId: UUID,
        @PathVariable candidateUserId: UUID,
    ): CandidateDetail = employerDashboardService.readCandidate(principal, jobId, candidateUserId)

    @PostMapping("/jobs/{jobId}/saved-candidates/{candidateUserId}")
    fun saveCandidate(
        @AuthenticationPrincipal principal: AuthenticatedUserPrincipal,
        @PathVariable jobId: UUID,
        @PathVariable candidateUserId: UUID,
    ): ResponseEntity<Void> {
        employerDashboardService.saveCandidate(principal, jobId, candidateUserId)
        return ResponseEntity.noContent().build()
    }

    @DeleteMapping("/jobs/{jobId}/saved-candidates/{candidateUserId}")
    fun unsaveCandidate(
        @AuthenticationPrincipal principal: AuthenticatedUserPrincipal,
        @PathVariable jobId: UUID,
        @PathVariable candidateUserId: UUID,
    ): ResponseEntity<Void> {
        employerDashboardService.unsaveCandidate(principal, jobId, candidateUserId)
        return ResponseEntity.noContent().build()
    }
}
