package com.hiringapp.candidate.service.profile

import com.hiringapp.candidate.persistence.model.profile.CandidateAvailabilityStatus
import com.hiringapp.candidate.persistence.model.profile.CandidateEmploymentType
import com.hiringapp.candidate.persistence.model.profile.CandidateProfileVisibility
import com.hiringapp.shared.auth.RoleCode
import java.time.Instant
import java.time.LocalDate
import java.util.UUID

data class CandidateProfileDetails(
    val account: CandidateProfileAccountDetails,
    val profile: CandidateProfileSnapshot,
)

data class CandidateProfileAccountDetails(
    val userId: UUID,
    val email: String,
    val displayName: String,
    val roles: Set<RoleCode>,
)

data class CandidateProfileSnapshot(
    val fullName: String,
    val headline: String?,
    val summary: String?,
    val city: String?,
    val countryCode: String?,
    val primaryRoleTitle: String?,
    val yearsOfExperience: Int?,
    val photoFileId: UUID?,
    val cvFileId: UUID?,
    val availabilityStatus: CandidateAvailabilityStatus,
    val settings: CandidateProfileSettingsDetails,
    val skills: List<CandidateSkillDetails>,
    val previousRoles: List<CandidatePreviousRoleDetails>,
    val createdAt: Instant,
    val updatedAt: Instant,
)

data class CandidateProfileSettingsDetails(
    val anonymous: Boolean,
    val profileVisibility: CandidateProfileVisibility,
    val discoverable: Boolean,
    val allowDirectMessages: Boolean,
    val jobAlertsEnabled: Boolean,
    val weeklySummaryEnabled: Boolean,
    val marketingEmailsEnabled: Boolean,
)

data class CandidateSkillDetails(
    val id: UUID,
    val name: String,
)

data class CandidatePreviousRoleDetails(
    val id: UUID,
    val companyName: String,
    val jobTitle: String,
    val employmentType: CandidateEmploymentType,
    val startDate: LocalDate,
    val endDate: LocalDate?,
    val description: String?,
    val sortOrder: Int,
    val skills: List<CandidateSkillDetails>,
)
