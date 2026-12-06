package com.hiringapp.employer.controller.response.internal

import java.util.UUID

data class EmployerMatchingContextResponse(
    val employerUserId: UUID,
    val discoveryAccessState: String,
    val jobContextState: String,
    val company: EmployerMatchingCompanyResponse?,
    val jobs: List<EmployerMatchingJobSummaryResponse>,
)

data class EmployerMatchingCompanyResponse(
    val companyId: UUID,
    val companyName: String,
    val verificationStatus: String,
    val role: String,
)

data class EmployerMatchingJobSummaryResponse(
    val jobId: UUID,
    val companyId: UUID,
    val companyName: String,
    val title: String,
    val status: String,
    val location: String?,
    val countryCode: String?,
    val remoteAllowed: Boolean,
    val skillCount: Int,
)

data class EmployerJobMatchingContextResponse(
    val jobId: UUID,
    val companyId: UUID,
    val companyName: String,
    val title: String,
    val description: String,
    val requirements: String?,
    val responsibilities: String?,
    val employmentType: String,
    val location: String?,
    val countryCode: String?,
    val remoteAllowed: Boolean,
    val status: String,
    val skills: List<EmployerJobMatchingSkillResponse>,
)

data class EmployerJobMatchingSkillResponse(
    val skillId: UUID,
    val skillName: String,
    val requirementLevel: String,
)
