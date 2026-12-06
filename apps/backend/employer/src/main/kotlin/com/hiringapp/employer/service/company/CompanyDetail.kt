package com.hiringapp.employer.service.company

import java.time.Instant
import java.util.UUID

data class CompanyDetail(
    val companyId: UUID,
    val companyName: String,
    val sizeRange: String?,
    val industry: String?,
    val website: String?,
    val location: String?,
    val countryCode: String?,
    val description: String?,
    val verificationStatus: String,
    val logoUrl: String?,
    val role: String,
    val createdAt: Instant,
    val updatedAt: Instant,
)

data class CreateCompanyCommand(
    val companyName: String,
    val description: String?,
    val website: String?,
    val industry: String?,
    val sizeRange: String?,
    val location: String?,
    val countryCode: String?,
)

data class UpdateCompanyCommand(
    val companyName: String?,
    val description: String?,
    val website: String?,
    val industry: String?,
    val sizeRange: String?,
    val location: String?,
    val countryCode: String?,
)

data class InviteDetail(
    val inviteId: UUID,
    val companyId: UUID,
    val invitedEmail: String,
    val inviteToken: String,
    val status: String,
    val invitedByUserId: UUID,
    val expiresAt: Instant,
    val createdAt: Instant,
)
