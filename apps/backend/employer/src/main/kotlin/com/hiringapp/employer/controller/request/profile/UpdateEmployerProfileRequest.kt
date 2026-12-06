package com.hiringapp.employer.controller.request.profile

import com.hiringapp.employer.persistence.model.profile.EmployerProfileVisibility
import jakarta.validation.Valid
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

data class UpdateEmployerProfileRequest(
    @field:NotBlank
    @field:Size(max = 200)
    val companyName: String,
    @field:NotBlank
    @field:Size(max = 150)
    val recruiterName: String,
    @field:Size(max = 160)
    val jobTitle: String?,
    @field:Size(max = 120)
    val department: String?,
    @field:Size(max = 30)
    val phone: String?,
    @field:Size(max = 120)
    val location: String?,
    @field:Valid
    val settings: UpdateEmployerProfileSettingsRequest,
)

data class UpdateEmployerProfileSettingsRequest(
    val profileVisibility: EmployerProfileVisibility,
    val discoverable: Boolean,
    val allowDirectMessages: Boolean,
    val candidateInterestAlerts: Boolean,
    val newMatchAlerts: Boolean,
    val weeklyDigestEnabled: Boolean,
    val marketingEmailsEnabled: Boolean,
)
