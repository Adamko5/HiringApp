package com.hiringapp.matching.service

import com.hiringapp.matching.client.CandidateDiscoveryPreviousRoleResponse
import com.hiringapp.matching.client.CandidateDiscoverySkillResponse
import com.hiringapp.matching.client.EmployerMatchingCompanyResponse
import com.hiringapp.matching.client.EmployerMatchingJobSummaryResponse
import java.util.UUID

data class EmployerDashboard(
    val employerUserId: UUID,
    val discoveryAccessState: String,
    val jobContextState: String,
    val company: EmployerMatchingCompanyResponse?,
    val jobs: List<EmployerMatchingJobSummaryResponse>,
    val defaultJobId: UUID?,
    val savedCandidateCount: Long,
    val totalDiscoverableCandidateCount: Long?,
)

data class CandidateSearchResultPage(
    val jobId: UUID,
    val total: Int,
    val limit: Int,
    val offset: Int,
    val candidates: List<CandidateCard>,
)

data class CandidateCard(
    val candidateUserId: UUID,
    val identityMode: String,
    val displayLabel: String,
    val headline: String?,
    val primaryRoleTitle: String?,
    val city: String?,
    val countryCode: String?,
    val yearsOfExperience: Int?,
    val availabilityStatus: String,
    val topSkills: List<CandidateDiscoverySkillResponse>,
    val relevanceScore: Int,
    val scoreFactors: List<String>,
    val saved: Boolean,
    val completenessScore: Int,
    val hasPhoto: Boolean,
)

data class CandidateDetail(
    val candidate: CandidateCard,
    val summary: String?,
    val previousRoles: List<CandidateDiscoveryPreviousRoleResponse>,
    val skills: List<CandidateDiscoverySkillResponse>,
    val hasCv: Boolean,
)

data class CandidateSearchFilters(
    val query: String?,
    val skillIds: Set<UUID>,
    val availabilityStatus: String?,
    val countryCode: String?,
    val minimumYearsOfExperience: Int?,
    val savedOnly: Boolean,
    val limit: Int,
    val offset: Int,
)
