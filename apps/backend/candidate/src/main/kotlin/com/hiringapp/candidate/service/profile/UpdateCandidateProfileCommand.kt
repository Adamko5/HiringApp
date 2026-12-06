package com.hiringapp.candidate.service.profile

import com.hiringapp.candidate.persistence.model.profile.CandidateAvailabilityStatus
import com.hiringapp.candidate.persistence.model.profile.CandidateEmploymentType
import com.hiringapp.candidate.persistence.model.profile.CandidateProfileVisibility
import java.time.LocalDate
import java.util.UUID

data class UpdateCandidateProfileCommand(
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
    val settings: UpdateCandidateProfileSettingsCommand,
    val skillIds: List<UUID>,
    val previousRoles: List<UpdateCandidatePreviousRoleCommand>,
)

data class UpdateCandidateProfileSettingsCommand(
    val anonymous: Boolean,
    val profileVisibility: CandidateProfileVisibility,
    val discoverable: Boolean,
    val allowDirectMessages: Boolean,
    val jobAlertsEnabled: Boolean,
    val weeklySummaryEnabled: Boolean,
    val marketingEmailsEnabled: Boolean,
)

data class UpdateCandidatePreviousRoleCommand(
    val id: UUID? = null,
    val companyName: String,
    val jobTitle: String,
    val employmentType: CandidateEmploymentType,
    val startDate: LocalDate,
    val endDate: LocalDate?,
    val description: String?,
    val sortOrder: Int? = null,
    val skillIds: List<UUID> = emptyList(),
)
