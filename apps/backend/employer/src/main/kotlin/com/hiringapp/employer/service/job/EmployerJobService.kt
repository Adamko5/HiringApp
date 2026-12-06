package com.hiringapp.employer.service.job

import java.time.Instant
import java.time.LocalDate
import java.util.UUID

interface EmployerJobService {
    fun readJobWorkspace(employerUserId: UUID): JobWorkspace

    fun listJobs(employerUserId: UUID): List<JobSummary>

    fun createJob(
        employerUserId: UUID,
        command: CreateJobCommand,
    ): JobDetail

    fun readJobDetail(
        employerUserId: UUID,
        jobId: UUID,
    ): JobDetail

    fun updateJob(
        employerUserId: UUID,
        jobId: UUID,
        command: UpdateJobCommand,
    ): JobDetail

    fun publishJob(
        employerUserId: UUID,
        jobId: UUID,
    ): JobDetail

    fun closeJob(
        employerUserId: UUID,
        jobId: UUID,
    ): JobDetail

    fun archiveJob(
        employerUserId: UUID,
        jobId: UUID,
    ): JobDetail

    fun searchSkills(query: String): List<SkillSearchResult>
}

data class JobWorkspace(
    val employerUserId: UUID,
    val state: WorkspaceState,
    val companies: List<CompanyAccess>,
    val activeJobCount: Int,
    val activeJobs: List<JobSummary>,
)

sealed interface WorkspaceState {
    data object Ready : WorkspaceState

    data object NoCompany : WorkspaceState

    data object ViewerOnly : WorkspaceState

    data object ProfileMissing : WorkspaceState
}

data class CompanyAccess(
    val companyId: UUID,
    val companyName: String,
    val verificationStatus: String,
    val role: String,
    val canCreate: Boolean,
    val canPublish: Boolean,
)

data class JobSummary(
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

data class JobDetail(
    val jobId: UUID,
    val company: CompanySummary,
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
    val skills: List<JobSkillDetail>,
    val managers: List<JobManagerSummary>,
    val createdAt: Instant,
    val updatedAt: Instant,
    val publishedAt: Instant?,
    val closedAt: Instant?,
    val allowedActions: JobAllowedActions,
)

data class CompanySummary(
    val companyId: UUID,
    val companyName: String,
    val verificationStatus: String,
)

data class JobSkillDetail(
    val skillId: UUID,
    val skillName: String,
    val requirementLevel: String,
)

data class JobManagerSummary(
    val employerUserId: UUID,
)

data class JobAllowedActions(
    val canEdit: Boolean,
    val canPublish: Boolean,
    val canClose: Boolean,
    val canArchive: Boolean,
)

data class CreateJobCommand(
    val companyId: UUID,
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
    val expiresAt: LocalDate?,
    val skills: List<JobSkillCommand>,
)

data class UpdateJobCommand(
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
    val expiresAt: LocalDate?,
    val skills: List<JobSkillCommand>,
)

data class JobSkillCommand(
    val skillId: UUID,
    val requirementLevel: String,
)

data class SkillSearchResult(
    val skillId: UUID,
    val name: String,
)
