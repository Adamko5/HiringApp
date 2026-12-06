package com.hiringapp.matching.client

import java.time.Instant
import java.time.LocalDate
import java.util.UUID

data class EmployerMatchingContextResponse(
    val employerUserId: UUID,
    val discoveryAccessState: String,
    val jobContextState: String,
    val company: EmployerMatchingCompanyResponse?,
    val jobs: List<EmployerMatchingJobSummaryResponse>,
)

data class EmployerMatchingCompanyResponse(
    val companyId: UUID,
    val companyName: String,
    val verificationStatus: String,
    val role: String,
)

data class EmployerMatchingJobSummaryResponse(
    val jobId: UUID,
    val companyId: UUID,
    val companyName: String,
    val title: String,
    val status: String,
    val location: String?,
    val countryCode: String?,
    val remoteAllowed: Boolean,
    val skillCount: Int,
)

data class EmployerJobMatchingContextResponse(
    val jobId: UUID,
    val companyId: UUID,
    val companyName: String,
    val title: String,
    val description: String,
    val requirements: String?,
    val responsibilities: String?,
    val employmentType: String,
    val location: String?,
    val countryCode: String?,
    val remoteAllowed: Boolean,
    val status: String,
    val skills: List<EmployerJobMatchingSkillResponse>,
)

data class EmployerJobMatchingSkillResponse(
    val skillId: UUID,
    val skillName: String,
    val requirementLevel: String,
)

data class CandidateDiscoveryProfileResponse(
    val candidateUserId: UUID,
    val identityMode: String,
    val displayLabel: String,
    val headline: String?,
    val summary: String?,
    val city: String?,
    val countryCode: String?,
    val primaryRoleTitle: String?,
    val yearsOfExperience: Int?,
    val availabilityStatus: String,
    val profileVisibility: String,
    val skills: List<CandidateDiscoverySkillResponse>,
    val previousRoles: List<CandidateDiscoveryPreviousRoleResponse>,
    val hasPhoto: Boolean,
    val hasCv: Boolean,
    val completenessScore: Int,
    val updatedAt: Instant,
)

data class CandidateDiscoveryProfileCountResponse(
    val count: Long,
)

data class CandidateDiscoverySkillResponse(
    val skillId: UUID,
    val name: String,
)

data class CandidateDiscoveryPreviousRoleResponse(
    val id: UUID,
    val companyName: String?,
    val jobTitle: String,
    val employmentType: String,
    val startDate: LocalDate,
    val endDate: LocalDate?,
    val description: String?,
    val skills: List<CandidateDiscoverySkillResponse>,
)
