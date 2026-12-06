package com.hiringapp.employer.controller.response.job

import java.time.Instant
import java.time.LocalDate
import java.util.UUID

data class JobDetailResponse(
    val jobId: UUID,
    val company: CompanySummaryResponse,
    val title: String,
    val description: String,
    val requirements: String?,
    val responsibilities: String?,
    val employmentType: String,
    val location: String?,
    val countryCode: String?,
    val remoteAllowed: Boolean,
    val salaryCurrency: String?,
    val salaryMin: Int?,
    val salaryMax: Int?,
    val salaryPeriod: String?,
    val status: String,
    val expiresAt: LocalDate?,
    val skills: List<JobSkillResponse>,
    val managers: List<JobManagerResponse>,
    val createdAt: Instant,
    val updatedAt: Instant,
    val publishedAt: Instant?,
    val closedAt: Instant?,
    val allowedActions: JobAllowedActionsResponse,
)

data class CompanySummaryResponse(
    val companyId: UUID,
    val companyName: String,
    val verificationStatus: String,
)

data class JobSkillResponse(
    val skillId: UUID,
    val skillName: String,
    val requirementLevel: String,
)

data class JobManagerResponse(
    val employerUserId: UUID,
)

data class JobAllowedActionsResponse(
    val canEdit: Boolean,
    val canPublish: Boolean,
    val canClose: Boolean,
    val canArchive: Boolean,
)
