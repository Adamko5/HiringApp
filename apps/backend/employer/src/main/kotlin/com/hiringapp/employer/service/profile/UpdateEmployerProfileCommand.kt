package com.hiringapp.employer.service.profile

import com.hiringapp.employer.persistence.model.profile.EmployerProfileVisibility

data class UpdateEmployerProfileCommand(
    val companyName: String,
    val recruiterName: String,
    val jobTitle: String?,
    val department: String?,
    val phone: String?,
    val location: String?,
    val settings: UpdateEmployerProfileSettingsCommand,
)

data class UpdateEmployerProfileSettingsCommand(
    val profileVisibility: EmployerProfileVisibility,
    val discoverable: Boolean,
    val allowDirectMessages: Boolean,
    val candidateInterestAlerts: Boolean,
    val newMatchAlerts: Boolean,
    val weeklyDigestEnabled: Boolean,
    val marketingEmailsEnabled: Boolean,
)
