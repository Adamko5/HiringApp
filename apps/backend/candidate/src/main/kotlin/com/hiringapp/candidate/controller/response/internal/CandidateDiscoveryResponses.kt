package com.hiringapp.candidate.controller.response.internal

import java.time.Instant
import java.time.LocalDate
import java.util.UUID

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
