package com.hiringapp.candidate.controller.request.profile
import com.hiringapp.candidate.persistence.model.profile.CandidateAvailabilityStatus
import com.hiringapp.candidate.persistence.model.profile.CandidateEmploymentType
import com.hiringapp.candidate.persistence.model.profile.CandidateProfileVisibility
import jakarta.validation.Valid
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotEmpty
import jakarta.validation.constraints.PositiveOrZero
import jakarta.validation.constraints.Size
import java.time.LocalDate
import java.util.UUID

data class UpdateCandidateProfileRequest(
    @field:NotBlank
    @field:Size(max = 150)
    val fullName: String,
    @field:Size(max = 160)
    val headline: String?,
    val summary: String?,
    @field:Size(max = 120)
    val city: String?,
    @field:Size(min = 2, max = 2)
    val countryCode: String?,
    @field:Size(max = 120)
    val primaryRoleTitle: String?,
    @field:PositiveOrZero
    val yearsOfExperience: Int?,
    val photoFileId: UUID?,
    val cvFileId: UUID?,
    val availabilityStatus: CandidateAvailabilityStatus,
    @field:Valid
    val settings: UpdateCandidateProfileSettingsRequest,
    val skillIds: List<UUID>,
    @field:Valid
    val previousRoles: List<UpdateCandidatePreviousRoleRequest>,
)

data class UpdateCandidateProfileSettingsRequest(
    val anonymous: Boolean,
    val profileVisibility: CandidateProfileVisibility,
    val discoverable: Boolean,
    val allowDirectMessages: Boolean,
    val jobAlertsEnabled: Boolean,
    val weeklySummaryEnabled: Boolean,
    val marketingEmailsEnabled: Boolean,
)

data class UpdateCandidatePreviousRoleRequest(
    val id: UUID? = null,
    @field:NotBlank
    @field:Size(max = 150)
    val companyName: String,
    @field:NotBlank
    @field:Size(max = 120)
    val jobTitle: String,
    val employmentType: CandidateEmploymentType,
    val startDate: LocalDate,
    val endDate: LocalDate?,
    val description: String?,
    @field:PositiveOrZero
    val sortOrder: Int? = null,
    val skillIds: List<UUID> = emptyList(),
)
