package com.hiringapp.employer.controller.response.profile

import com.hiringapp.employer.persistence.model.profile.EmployerProfileVisibility
import java.time.Instant
import java.util.UUID

data class EmployerProfileResponse(
    val account: EmployerAccountResponse,
    val profile: EmployerProfileSnapshotResponse,
)

data class EmployerAccountResponse(
    val userId: UUID,
    val email: String,
    val displayName: String,
    val roles: List<String>,
)

data class EmployerProfileSnapshotResponse(
    val companyName: String,
    val recruiterName: String,
    val jobTitle: String?,
    val department: String?,
    val phone: String?,
    val location: String?,
    val settings: EmployerProfileSettingsResponse,
    val createdAt: Instant,
    val updatedAt: Instant,
)

data class EmployerProfileSettingsResponse(
    val profileVisibility: EmployerProfileVisibility,
    val discoverable: Boolean,
    val allowDirectMessages: Boolean,
    val candidateInterestAlerts: Boolean,
    val newMatchAlerts: Boolean,
    val weeklyDigestEnabled: Boolean,
    val marketingEmailsEnabled: Boolean,
)
