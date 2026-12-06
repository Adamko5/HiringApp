package com.hiringapp.matching.service

import com.hiringapp.matching.client.CandidateDiscoveryProfileResponse
import com.hiringapp.matching.client.CandidateDiscoverySkillResponse
import com.hiringapp.matching.client.EmployerJobMatchingContextResponse
import com.hiringapp.matching.client.MatchingDownstreamClient
import com.hiringapp.matching.persistence.model.SavedCandidateDbo
import com.hiringapp.matching.persistence.repository.SavedCandidateRepository
import com.hiringapp.matching.service.review.CandidateReviewService
import com.hiringapp.shared.auth.AuthenticatedUserPrincipal
import com.hiringapp.shared.auth.RoleCode
import com.hiringapp.shared.auth.UserAccountStatus
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.Mock
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import java.time.Instant
import java.util.UUID

@ExtendWith(MockitoExtension::class)
class EmployerDashboardServiceTest {
    @Mock
    private lateinit var downstreamClient: MatchingDownstreamClient

    @Mock
    private lateinit var savedCandidateRepository: SavedCandidateRepository

    @Mock
    private lateinit var reviewService: CandidateReviewService

    private lateinit var service: EmployerDashboardService

    private val employerUserId = UUID.fromString("00000000-0000-0000-0000-000000000001")
    private val companyId = UUID.fromString("00000000-0000-0000-0000-000000000010")
    private val jobId = UUID.fromString("00000000-0000-0000-0000-000000000100")
    private val candidateUserId = UUID.fromString("00000000-0000-0000-0000-000000001000")

    @BeforeEach
    fun setUp() {
        service = EmployerDashboardService(downstreamClient, savedCandidateRepository, reviewService)
    }

    @Test
    fun `listCandidates treats team shortlist as saved`() {
        whenever(downstreamClient.readJobContext(principal, jobId)).thenReturn(jobContext())
        whenever(savedCandidateRepository.findByEmployerUserIdAndJobId(employerUserId, jobId)).thenReturn(emptyList())
        whenever(reviewService.listShortlistedCandidateIds(principal, jobId)).thenReturn(setOf(candidateUserId))
        whenever(downstreamClient.listCandidates(principal)).thenReturn(listOf(candidateProfile()))

        val result =
            service.listCandidates(
                principal = principal,
                jobId = jobId,
                filters = filters(savedOnly = true),
            )

        assertEquals(1, result.total)
        assertEquals(candidateUserId, result.candidates.single().candidateUserId)
        assertTrue(result.candidates.single().saved)
    }

    @Test
    fun `unsaveCandidate clears all legacy rows for the job candidate pair`() {
        whenever(downstreamClient.readJobContext(principal, jobId)).thenReturn(jobContext())

        service.unsaveCandidate(principal, jobId, candidateUserId)

        verify(savedCandidateRepository).deleteByJobIdAndCandidateUserId(jobId, candidateUserId)
        verify(savedCandidateRepository, never())
            .deleteByEmployerUserIdAndJobIdAndCandidateUserId(employerUserId, jobId, candidateUserId)
        verify(reviewService).setShortlisted(principal, jobId, candidateUserId, shortlisted = false)
    }

    @Test
    fun `listCandidates keeps legacy saved rows during compatibility period`() {
        whenever(downstreamClient.readJobContext(principal, jobId)).thenReturn(jobContext())
        whenever(savedCandidateRepository.findByEmployerUserIdAndJobId(employerUserId, jobId))
            .thenReturn(listOf(SavedCandidateDbo(employerUserId, jobId, candidateUserId)))
        whenever(reviewService.listShortlistedCandidateIds(principal, jobId)).thenReturn(emptySet())
        whenever(downstreamClient.listCandidates(principal)).thenReturn(listOf(candidateProfile()))

        val result =
            service.listCandidates(
                principal = principal,
                jobId = jobId,
                filters = filters(savedOnly = true),
            )

        assertEquals(1, result.total)
        assertTrue(result.candidates.single().saved)
    }

    private val principal =
        AuthenticatedUserPrincipal(
            userId = employerUserId,
            email = "employer@example.com",
            displayName = "Employer",
            roles = setOf(RoleCode.EMPLOYER),
            status = UserAccountStatus.ACTIVE,
        )

    private fun filters(savedOnly: Boolean) =
        CandidateSearchFilters(
            query = null,
            skillIds = emptySet(),
            availabilityStatus = null,
            countryCode = null,
            minimumYearsOfExperience = null,
            savedOnly = savedOnly,
            limit = 20,
            offset = 0,
        )

    private fun jobContext() =
        EmployerJobMatchingContextResponse(
            jobId = jobId,
            companyId = companyId,
            companyName = "Acme",
            title = "Backend Engineer",
            description = "Build systems",
            requirements = null,
            responsibilities = null,
            employmentType = "FULL_TIME",
            location = "Budapest",
            countryCode = "HU",
            remoteAllowed = true,
            status = "PUBLISHED",
            skills = emptyList(),
        )

    private fun candidateProfile() =
        CandidateDiscoveryProfileResponse(
            candidateUserId = candidateUserId,
            identityMode = "PUBLIC",
            displayLabel = "Candidate",
            headline = "Backend Engineer",
            summary = "Builds services",
            city = "Budapest",
            countryCode = "HU",
            primaryRoleTitle = "Backend Engineer",
            yearsOfExperience = 5,
            availabilityStatus = "OPEN",
            profileVisibility = "PUBLIC",
            skills = listOf(CandidateDiscoverySkillResponse(UUID.randomUUID(), "Kotlin")),
            previousRoles = emptyList(),
            hasPhoto = false,
            hasCv = false,
            completenessScore = 90,
            updatedAt = Instant.parse("2026-01-01T00:00:00Z"),
        )
}
