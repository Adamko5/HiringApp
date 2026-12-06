package com.hiringapp.employer.service.job

import com.hiringapp.employer.controller.response.internal.EmployerJobMatchingContextResponse
import com.hiringapp.employer.controller.response.internal.EmployerJobMatchingSkillResponse
import com.hiringapp.employer.controller.response.internal.EmployerMatchingCompanyResponse
import com.hiringapp.employer.controller.response.internal.EmployerMatchingContextResponse
import com.hiringapp.employer.controller.response.internal.EmployerMatchingJobSummaryResponse
import com.hiringapp.employer.exception.job.JobNotFoundException
import com.hiringapp.employer.persistence.model.job.CompanyEmployerRole
import com.hiringapp.employer.persistence.model.job.JobStatus
import com.hiringapp.employer.persistence.repository.job.CompanyEmployerRepository
import com.hiringapp.employer.persistence.repository.job.EmployerSkillRepository
import com.hiringapp.employer.persistence.repository.job.JobRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

@Service
class EmployerMatchingContextService(
    private val companyEmployerRepository: CompanyEmployerRepository,
    private val jobRepository: JobRepository,
    private val skillRepository: EmployerSkillRepository,
) {
    @Transactional(readOnly = true)
    fun readContext(employerUserId: UUID): EmployerMatchingContextResponse {
        val memberships =
            companyEmployerRepository
                .findByEmployerUserId(employerUserId)
                .filter { !it.company.isDeleted }

        val manageableMemberships =
            memberships.filter { it.role != CompanyEmployerRole.VIEWER.name }

        val discoveryState =
            when {
                memberships.isEmpty() -> "NO_COMPANY"
                manageableMemberships.isEmpty() -> "VIEWER_ONLY"
                else -> "READY"
            }

        val companyIds = manageableMemberships.map { it.companyId }
        val publishedJobs = if (companyIds.isEmpty()) emptyList() else jobRepository.findPublishedByCompanyIds(companyIds)
        val skillNames =
            skillRepository
                .findAllById(publishedJobs.flatMap { it.jobSkills.map { skill -> skill.skillId } }.distinct())
                .associate { it.id to it.name }

        val jobs =
            publishedJobs
                .filter { canManageJob(employerUserId, it.companyId, it.jobManagers.map { manager -> manager.employerUserId }) }
                .map { job ->
                    EmployerMatchingJobSummaryResponse(
                        jobId = job.id,
                        companyId = job.companyId,
                        companyName = job.company.companyName,
                        title = job.title,
                        status = job.status,
                        location = job.location,
                        countryCode = job.countryCode,
                        remoteAllowed = job.remoteAllowed,
                        skillCount = job.jobSkills.count { skillNames.containsKey(it.skillId) },
                    )
                }

        val company =
            manageableMemberships.firstOrNull()?.let {
                EmployerMatchingCompanyResponse(
                    companyId = it.companyId,
                    companyName = it.company.companyName,
                    verificationStatus = it.company.verificationStatus,
                    role = it.role,
                )
            }

        return EmployerMatchingContextResponse(
            employerUserId = employerUserId,
            discoveryAccessState = discoveryState,
            jobContextState = if (jobs.isEmpty()) "NO_MANAGED_JOBS" else "HAS_JOBS",
            company = company,
            jobs = jobs,
        )
    }

    @Transactional(readOnly = true)
    fun readJobMatchingContext(
        employerUserId: UUID,
        jobId: UUID,
    ): EmployerJobMatchingContextResponse {
        val context = readContext(employerUserId)
        if (context.discoveryAccessState != "READY") {
            throw JobNotFoundException("Employer cannot run matching")
        }

        val allowedJobIds = context.jobs.map { it.jobId }.toSet()
        if (jobId !in allowedJobIds) {
            throw JobNotFoundException("Job $jobId not found or not available for matching")
        }

        val job =
            jobRepository.findWithDetailsById(jobId)
                ?: throw JobNotFoundException("Job $jobId not found")
        if (job.status != JobStatus.PUBLISHED.name) {
            throw JobNotFoundException("Job $jobId is not published")
        }

        val skillsById = skillRepository.findAllById(job.jobSkills.map { it.skillId }).associate { it.id to it.name }

        return EmployerJobMatchingContextResponse(
            jobId = job.id,
            companyId = job.companyId,
            companyName = job.company.companyName,
            title = job.title,
            description = job.description,
            requirements = job.requirements,
            responsibilities = job.responsibilities,
            employmentType = job.employmentType,
            location = job.location,
            countryCode = job.countryCode,
            remoteAllowed = job.remoteAllowed,
            status = job.status,
            skills =
                job.jobSkills.map {
                    EmployerJobMatchingSkillResponse(
                        skillId = it.skillId,
                        skillName = skillsById[it.skillId] ?: it.skillId.toString(),
                        requirementLevel = it.requirementLevel,
                    )
                },
        )
    }

    private fun canManageJob(
        employerUserId: UUID,
        companyId: UUID,
        managerIds: List<UUID>,
    ): Boolean {
        val membership = companyEmployerRepository.findByCompanyIdAndEmployerUserId(companyId, employerUserId) ?: return false
        val role = CompanyEmployerRole.valueOf(membership.role)
        return role == CompanyEmployerRole.ADMIN || (role == CompanyEmployerRole.MEMBER && employerUserId in managerIds)
    }
}
