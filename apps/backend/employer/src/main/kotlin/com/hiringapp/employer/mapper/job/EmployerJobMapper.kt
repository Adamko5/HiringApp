package com.hiringapp.employer.mapper.job

import com.hiringapp.employer.persistence.model.job.CompanyDbo
import com.hiringapp.employer.persistence.model.job.CompanyEmployerDbo
import com.hiringapp.employer.persistence.model.job.CompanyEmployerRole
import com.hiringapp.employer.persistence.model.job.JobDbo
import com.hiringapp.employer.persistence.model.job.JobManagerDbo
import com.hiringapp.employer.persistence.model.job.JobSkillDbo
import com.hiringapp.employer.persistence.model.job.JobStatus
import com.hiringapp.employer.persistence.model.job.SkillDbo
import com.hiringapp.employer.service.job.CompanyAccess
import com.hiringapp.employer.service.job.CompanySummary
import com.hiringapp.employer.service.job.CreateJobCommand
import com.hiringapp.employer.service.job.JobAllowedActions
import com.hiringapp.employer.service.job.JobDetail
import com.hiringapp.employer.service.job.JobManagerSummary
import com.hiringapp.employer.service.job.JobSkillCommand
import com.hiringapp.employer.service.job.JobSkillDetail
import com.hiringapp.employer.service.job.JobSummary
import com.hiringapp.employer.service.job.SkillSearchResult
import com.hiringapp.employer.service.job.WorkspaceState
import org.springframework.stereotype.Component
import java.util.UUID

@Component
class EmployerJobMapper {
    fun toCompanyAccess(
        ce: CompanyEmployerDbo,
        company: CompanyDbo,
    ): CompanyAccess {
        val role = CompanyEmployerRole.valueOf(ce.role)
        val canCreate = role == CompanyEmployerRole.ADMIN || role == CompanyEmployerRole.MEMBER
        val canPublish = canCreate
        return CompanyAccess(
            companyId = company.id,
            companyName = company.companyName,
            verificationStatus = company.verificationStatus,
            role = ce.role,
            canCreate = canCreate,
            canPublish = canPublish,
        )
    }

    fun toWorkspaceState(companies: List<CompanyAccess>): WorkspaceState {
        if (companies.isEmpty()) return WorkspaceState.NoCompany
        if (companies.all { it.role == CompanyEmployerRole.VIEWER.name }) return WorkspaceState.ViewerOnly
        if (companies.none { it.canCreate }) return WorkspaceState.ViewerOnly
        return WorkspaceState.Ready
    }

    fun toSkillSearchResult(skill: SkillDbo): SkillSearchResult =
        SkillSearchResult(
            skillId = skill.id,
            name = skill.name,
        )

    fun toJobSummary(
        job: JobDbo,
        currentEmployerId: UUID,
        companyEmployers: List<CompanyEmployerDbo>,
        skillsById: Map<UUID, String>,
    ): JobSummary {
        val companyCe = companyEmployers.firstOrNull { it.companyId == job.companyId }
        val access = computeJobAccess(job, currentEmployerId, companyCe)
        val requiredSkills =
            job.jobSkills
                .filter { it.requirementLevel == "REQUIRED" }
                .map { skillsById[it.skillId] ?: it.skillId.toString() }

        return JobSummary(
            jobId = job.id,
            companyId = job.companyId,
            companyName = job.company.companyName,
            title = job.title,
            status = job.status,
            employmentType = job.employmentType,
            location = job.location,
            remoteAllowed = job.remoteAllowed,
            countryCode = job.countryCode,
            requiredSkillNames = requiredSkills,
            updatedAt = job.updatedAt,
            publishedAt = job.publishedAt,
            canEdit = access.canEdit,
            canPublish = access.canPublish,
            canClose = access.canClose,
            canArchive = access.canArchive,
        )
    }

    fun toJobDetail(
        job: JobDbo,
        currentEmployerId: UUID,
        skillsById: Map<UUID, String>,
        companyEmployers: List<CompanyEmployerDbo>,
    ): JobDetail {
        val companyCe = companyEmployers.firstOrNull { it.companyId == job.companyId }
        val access = computeJobAccess(job, currentEmployerId, companyCe)

        return JobDetail(
            jobId = job.id,
            company =
                CompanySummary(
                    companyId = job.company.id,
                    companyName = job.company.companyName,
                    verificationStatus = job.company.verificationStatus,
                ),
            title = job.title,
            description = job.description,
            requirements = job.requirements,
            responsibilities = job.responsibilities,
            employmentType = job.employmentType,
            location = job.location,
            countryCode = job.countryCode,
            remoteAllowed = job.remoteAllowed,
            salaryCurrency = job.salaryCurrency,
            salaryMin = job.salaryMin,
            salaryMax = job.salaryMax,
            salaryPeriod = job.salaryPeriod,
            status = job.status,
            expiresAt = job.expiresAt,
            skills =
                job.jobSkills.map { js ->
                    JobSkillDetail(
                        skillId = js.skillId,
                        skillName = skillsById[js.skillId] ?: js.skillId.toString(),
                        requirementLevel = js.requirementLevel,
                    )
                },
            managers =
                job.jobManagers.map { jm ->
                    JobManagerSummary(employerUserId = jm.employerUserId)
                },
            createdAt = job.createdAt,
            updatedAt = job.updatedAt,
            publishedAt = job.publishedAt,
            closedAt = job.closedAt,
            allowedActions = access,
        )
    }

    private fun computeJobAccess(
        job: JobDbo,
        currentEmployerId: UUID,
        companyCe: CompanyEmployerDbo?,
    ): JobAllowedActions {
        if (companyCe == null) {
            return JobAllowedActions(false, false, false, false)
        }
        val role = CompanyEmployerRole.valueOf(companyCe.role)
        val isManager = job.jobManagers.any { it.employerUserId == currentEmployerId }
        val canManage = role == CompanyEmployerRole.ADMIN || (role == CompanyEmployerRole.MEMBER && isManager)

        val isDraft = job.isDraft
        val isPublished = job.isPublished
        val isClosed = job.isClosed
        val isArchived = job.isArchived

        val canEdit = canManage && (isDraft || isPublished)
        val canPublish = canManage && isDraft
        val canClose = canManage && isPublished
        val canArchive = canManage && (isDraft || isClosed)

        return JobAllowedActions(canEdit, canPublish, canClose, canArchive)
    }

    fun toJobSkillDbo(
        jobId: UUID,
        cmd: JobSkillCommand,
    ): JobSkillDbo =
        JobSkillDbo(
            jobId = jobId,
            skillId = cmd.skillId,
            requirementLevel = cmd.requirementLevel,
        )

    fun toJobManagerDbo(
        jobId: UUID,
        employerUserId: UUID,
    ): JobManagerDbo =
        JobManagerDbo(
            jobId = jobId,
            employerUserId = employerUserId,
        )
}
