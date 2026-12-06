package com.hiringapp.employer.controller.response.job

import java.time.Instant
import java.util.UUID

data class JobWorkspaceResponse(
    val employerUserId: UUID,
    val state: String,
    val companies: List<CompanyAccessResponse>,
    val activeJobCount: Int,
    val activeJobs: List<JobSummaryResponse>,
)

data class CompanyAccessResponse(
    val companyId: UUID,
    val companyName: String,
    val verificationStatus: String,
    val role: String,
    val canCreate: Boolean,
    val canPublish: Boolean,
)

data class JobSummaryResponse(
    val jobId: UUID,
    val companyId: UUID,
    val companyName: String,
    val title: String,
    val status: String,
    val employmentType: String,
    val location: String?,
    val remoteAllowed: Boolean,
    val countryCode: String?,
    val requiredSkillNames: List<String>,
    val updatedAt: Instant,
    val publishedAt: Instant?,
    val canEdit: Boolean,
    val canPublish: Boolean,
    val canClose: Boolean,
    val canArchive: Boolean,
)
