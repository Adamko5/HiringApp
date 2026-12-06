package com.hiringapp.candidate.controller.response.profile
import com.hiringapp.candidate.persistence.model.profile.CandidateAvailabilityStatus
import com.hiringapp.candidate.persistence.model.profile.CandidateEmploymentType
import com.hiringapp.candidate.persistence.model.profile.CandidateProfileVisibility
import java.time.Instant
import java.time.LocalDate
import java.util.UUID

data class CandidateProfileResponse(
    val account: CandidateAccountResponse,
    val profile: CandidateProfileSnapshotResponse,
)

data class CandidateAccountResponse(
    val userId: UUID,
    val email: String,
    val displayName: String,
    val roles: List<String>,
)

data class CandidateProfileSnapshotResponse(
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
    val settings: CandidateProfileSettingsResponse,
    val skills: List<CandidateSkillResponse>,
    val previousRoles: List<CandidatePreviousRoleResponse>,
    val createdAt: Instant,
    val updatedAt: Instant,
)

data class CandidateProfileSettingsResponse(
    val anonymous: Boolean,
    val profileVisibility: CandidateProfileVisibility,
    val discoverable: Boolean,
    val allowDirectMessages: Boolean,
    val jobAlertsEnabled: Boolean,
    val weeklySummaryEnabled: Boolean,
    val marketingEmailsEnabled: Boolean,
)

data class CandidateSkillResponse(
    val id: UUID,
    val name: String,
)

data class CandidatePreviousRoleResponse(
    val id: UUID,
    val companyName: String,
    val jobTitle: String,
    val employmentType: CandidateEmploymentType,
    val startDate: LocalDate,
    val endDate: LocalDate?,
    val description: String?,
    val sortOrder: Int,
    val skills: List<CandidateSkillResponse>,
)
