package com.hiringapp.employer.controller.response.company

import java.time.Instant
import java.util.UUID

data class CompanyResponse(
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
