package com.hiringapp.employer.service.profile

import com.hiringapp.employer.persistence.model.profile.EmployerProfileVisibility
import com.hiringapp.shared.auth.RoleCode
import java.time.Instant
import java.util.UUID

data class EmployerProfileDetails(
    val account: EmployerProfileAccountDetails,
    val profile: EmployerProfileSnapshot,
)

data class EmployerProfileAccountDetails(
    val userId: UUID,
    val email: String,
    val displayName: String,
    val roles: Set<RoleCode>,
)

data class EmployerProfileSnapshot(
    val companyName: String,
    val recruiterName: String,
    val jobTitle: String?,
    val department: String?,
    val phone: String?,
    val location: String?,
    val settings: EmployerProfileSettingsDetails,
    val createdAt: Instant,
    val updatedAt: Instant,
)

data class EmployerProfileSettingsDetails(
    val profileVisibility: EmployerProfileVisibility,
    val discoverable: Boolean,
    val allowDirectMessages: Boolean,
    val candidateInterestAlerts: Boolean,
    val newMatchAlerts: Boolean,
    val weeklyDigestEnabled: Boolean,
    val marketingEmailsEnabled: Boolean,
)
