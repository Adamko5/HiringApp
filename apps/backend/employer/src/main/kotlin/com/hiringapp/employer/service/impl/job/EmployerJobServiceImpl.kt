package com.hiringapp.employer.service.impl.job

import com.hiringapp.employer.exception.job.CompanyAccessDeniedException
import com.hiringapp.employer.exception.job.CompanyNotFoundException
import com.hiringapp.employer.exception.job.InvalidJobTransitionException
import com.hiringapp.employer.exception.job.JobAccessDeniedException
import com.hiringapp.employer.exception.job.JobNotFoundException
import com.hiringapp.employer.exception.job.JobValidationException
import com.hiringapp.employer.exception.job.SkillNotFoundException
import com.hiringapp.employer.mapper.job.EmployerJobMapper
import com.hiringapp.employer.persistence.model.job.CompanyDbo
import com.hiringapp.employer.persistence.model.job.CompanyEmployerRole
import com.hiringapp.employer.persistence.model.job.EmploymentType
import com.hiringapp.employer.persistence.model.job.JobDbo
import com.hiringapp.employer.persistence.model.job.JobSkillRequirementLevel
import com.hiringapp.employer.persistence.model.job.SalaryPeriod
import com.hiringapp.employer.persistence.repository.job.CompanyEmployerRepository
import com.hiringapp.employer.persistence.repository.job.CompanyRepository
import com.hiringapp.employer.persistence.repository.job.EmployerSkillRepository
import com.hiringapp.employer.persistence.repository.job.JobRepository
import com.hiringapp.employer.service.job.CreateJobCommand
import com.hiringapp.employer.service.job.EmployerJobService
import com.hiringapp.employer.service.job.JobDetail
import com.hiringapp.employer.service.job.JobSkillCommand
import com.hiringapp.employer.service.job.JobSummary
import com.hiringapp.employer.service.job.JobWorkspace
import com.hiringapp.employer.service.job.SkillSearchResult
import com.hiringapp.employer.service.job.UpdateJobCommand
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

@Service
class EmployerJobServiceImpl(
    private val companyRepository: CompanyRepository,
    private val companyEmployerRepository: CompanyEmployerRepository,
    private val jobRepository: JobRepository,
    private val skillRepository: EmployerSkillRepository,
    private val jobMapper: EmployerJobMapper,
) : EmployerJobService {
    @Transactional(readOnly = true)
    override fun readJobWorkspace(employerUserId: UUID): JobWorkspace {
        val employerMemberships = companyEmployerRepository.findByEmployerUserId(employerUserId)
        val companies =
            employerMemberships
                .filter { !it.company.isDeleted }
                .map { jobMapper.toCompanyAccess(it, it.company) }

        val state = jobMapper.toWorkspaceState(companies)
        val activeJobs = listJobs(employerUserId)

        return JobWorkspace(
            employerUserId = employerUserId,
            state = state,
            companies = companies,
            activeJobCount = activeJobs.size,
            activeJobs = activeJobs,
        )
    }

    @Transactional(readOnly = true)
    override fun listJobs(employerUserId: UUID): List<JobSummary> {
        val companyIds = getVisibleCompanyIds(employerUserId)
        if (companyIds.isEmpty()) return emptyList()

        val companyEmployers = companyEmployerRepository.findByEmployerUserId(employerUserId)
        val jobs = jobRepository.findActiveByCompanyIds(companyIds)
        val skillIds = jobs.flatMap { job -> job.jobSkills.map { it.skillId } }.distinct()
        val skillsById =
            if (skillIds.isEmpty()) {
                emptyMap()
            } else {
                skillRepository.findAllById(skillIds).associate { it.id to it.name }
            }

        return jobs.map { jobMapper.toJobSummary(it, employerUserId, companyEmployers, skillsById) }
    }

    @Transactional
    override fun createJob(
        employerUserId: UUID,
        command: CreateJobCommand,
    ): JobDetail {
        val companyCe = resolveCompanyAccess(employerUserId, command.companyId)
        requireNonViewer(companyCe.role, "create jobs")

        validateJobCommand(
            title = command.title,
            description = command.description,
            employmentType = command.employmentType,
            countryCode = command.countryCode,
            salaryMin = command.salaryMin,
            salaryMax = command.salaryMax,
            salaryPeriod = command.salaryPeriod,
            skills = command.skills,
        )

        val job =
            JobDbo(
                id = UUID.randomUUID(),
                companyId = command.companyId,
                title = command.title.trim(),
                description = command.description.trim(),
                employmentType = command.employmentType,
            )

        job.updateDetails(
            title = command.title,
            description = command.description,
            requirements = command.requirements,
            responsibilities = command.responsibilities,
            employmentType = command.employmentType,
            location = command.location,
            countryCode = command.countryCode,
            remoteAllowed = command.remoteAllowed,
            salaryCurrency = command.salaryCurrency,
            salaryMin = command.salaryMin,
            salaryMax = command.salaryMax,
            salaryPeriod = command.salaryPeriod,
            expiresAt = command.expiresAt,
        )

        val skillDbos = command.skills.map { jobMapper.toJobSkillDbo(job.id, it) }
        job.replaceSkills(skillDbos)

        job.addManager(jobMapper.toJobManagerDbo(job.id, employerUserId))
        job.attachCompany(companyCe.company)

        val saved = jobRepository.save(job)
        return toJobDetail(saved, employerUserId)
    }

    @Transactional(readOnly = true)
    override fun readJobDetail(
        employerUserId: UUID,
        jobId: UUID,
    ): JobDetail {
        val companyIds = getVisibleCompanyIds(employerUserId)
        val job =
            jobRepository.findByCompanyIdsAndId(companyIds, jobId)
                ?: throw JobNotFoundException("Job $jobId not found or not accessible")

        val skillIds = job.jobSkills.map { it.skillId }
        val skillsById = skillRepository.findAllById(skillIds).associate { it.id to it.name }
        val companyEmployers = companyEmployerRepository.findByEmployerUserId(employerUserId)

        return jobMapper.toJobDetail(job, employerUserId, skillsById, companyEmployers)
    }

    @Transactional
    override fun updateJob(
        employerUserId: UUID,
        jobId: UUID,
        command: UpdateJobCommand,
    ): JobDetail {
        val job = resolveManageableJob(employerUserId, jobId)
        if (job.isArchived || job.isClosed) {
            throw InvalidJobTransitionException("Cannot update a closed or archived job")
        }

        validateJobCommand(
            title = command.title,
            description = command.description,
            employmentType = command.employmentType,
            countryCode = command.countryCode,
            salaryMin = command.salaryMin,
            salaryMax = command.salaryMax,
            salaryPeriod = command.salaryPeriod,
            skills = command.skills,
        )

        job.updateDetails(
            title = command.title,
            description = command.description,
            requirements = command.requirements,
            responsibilities = command.responsibilities,
            employmentType = command.employmentType,
            location = command.location,
            countryCode = command.countryCode,
            remoteAllowed = command.remoteAllowed,
            salaryCurrency = command.salaryCurrency,
            salaryMin = command.salaryMin,
            salaryMax = command.salaryMax,
            salaryPeriod = command.salaryPeriod,
            expiresAt = command.expiresAt,
        )

        val skillDbos = command.skills.map { jobMapper.toJobSkillDbo(job.id, it) }
        job.replaceSkills(skillDbos)

        val saved = jobRepository.save(job)
        return toJobDetail(saved, employerUserId)
    }

    @Transactional
    override fun publishJob(
        employerUserId: UUID,
        jobId: UUID,
    ): JobDetail {
        val job = resolveManageableJob(employerUserId, jobId)

        if (job.isPublished) {
            return toJobDetail(job, employerUserId)
        }
        if (!job.isDraft) {
            throw InvalidJobTransitionException("Only draft jobs can be published")
        }

        val publishErrors = mutableListOf<String>()

        if (job.title.isBlank()) publishErrors.add("title is required")
        if (job.description.isBlank()) publishErrors.add("description is required")
        if (job.employmentType.isBlank()) publishErrors.add("employment type is required")
        if (job.location.isNullOrBlank() && !job.remoteAllowed) {
            publishErrors.add("location is required when remote is not allowed")
        }
        if (job.jobSkills.none { it.requirementLevel == JobSkillRequirementLevel.REQUIRED.name }) {
            publishErrors.add("at least one REQUIRED skill is needed for publishing")
        }
        if (publishErrors.isNotEmpty()) {
            throw JobValidationException("Cannot publish job: ${publishErrors.joinToString("; ")}")
        }

        job.publish()
        val saved = jobRepository.save(job)
        return toJobDetail(saved, employerUserId)
    }

    @Transactional
    override fun closeJob(
        employerUserId: UUID,
        jobId: UUID,
    ): JobDetail {
        val job = resolveManageableJob(employerUserId, jobId)
        if (!job.isPublished) {
            throw InvalidJobTransitionException("Only published jobs can be closed")
        }

        job.close()
        val saved = jobRepository.save(job)
        return toJobDetail(saved, employerUserId)
    }

    @Transactional
    override fun archiveJob(
        employerUserId: UUID,
        jobId: UUID,
    ): JobDetail {
        val job = resolveManageableJob(employerUserId, jobId)
        if (job.isArchived) {
            throw InvalidJobTransitionException("Job is already archived")
        }

        job.archive()
        val saved = jobRepository.save(job)
        return toJobDetail(saved, employerUserId)
    }

    @Transactional(readOnly = true)
    override fun searchSkills(query: String): List<SkillSearchResult> {
        val normalizedQuery = query.trim()
        if (normalizedQuery.length < 2) return emptyList()
        return skillRepository
            .findByNameContainingIgnoreCaseOrderByName(normalizedQuery)
            .map { jobMapper.toSkillSearchResult(it) }
    }

    // --- private helpers ---

    private fun getManagedCompanyIds(employerUserId: UUID): List<UUID> =
        companyEmployerRepository
            .findByEmployerUserId(employerUserId)
            .filter { !it.company.isDeleted && it.role != CompanyEmployerRole.VIEWER.name }
            .map { it.companyId }

    private fun getVisibleCompanyIds(employerUserId: UUID): List<UUID> =
        companyEmployerRepository
            .findByEmployerUserId(employerUserId)
            .filter { !it.company.isDeleted }
            .map { it.companyId }

    private fun resolveCompanyAccess(
        employerUserId: UUID,
        companyId: UUID,
    ): MembershipWithRole {
        val company =
            companyRepository.findByIdAndDeletedAtIsNull(companyId)
                ?: throw CompanyNotFoundException("Company $companyId not found or deleted")
        val ce =
            companyEmployerRepository.findByCompanyIdAndEmployerUserId(companyId, employerUserId)
                ?: throw CompanyAccessDeniedException("Employer $employerUserId does not belong to company $companyId")
        return MembershipWithRole(role = ce.role, company = company)
    }

    private fun resolveManageableJob(
        employerUserId: UUID,
        jobId: UUID,
    ): JobDbo {
        val companyIds = getManagedCompanyIds(employerUserId)
        val job =
            jobRepository.findByCompanyIdsAndId(companyIds, jobId)
                ?: throw JobNotFoundException("Job $jobId not found or not manageable")

        val companyCe = companyEmployerRepository.findByCompanyIdAndEmployerUserId(job.companyId, employerUserId)
        val role = CompanyEmployerRole.valueOf(companyCe?.role ?: CompanyEmployerRole.VIEWER.name)
        val isManager = job.jobManagers.any { it.employerUserId == employerUserId }

        val canManage = role == CompanyEmployerRole.ADMIN || (role == CompanyEmployerRole.MEMBER && isManager)
        if (!canManage) {
            throw JobAccessDeniedException("Employer $employerUserId cannot manage job $jobId")
        }

        return job
    }

    private fun requireNonViewer(
        role: String,
        action: String,
    ) {
        if (role == CompanyEmployerRole.VIEWER.name) {
            throw CompanyAccessDeniedException("Viewer role cannot $action")
        }
    }

    private fun validateJobCommand(
        title: String,
        description: String,
        employmentType: String,
        countryCode: String?,
        salaryMin: Int?,
        salaryMax: Int?,
        salaryPeriod: String?,
        skills: List<JobSkillCommand>,
    ) {
        if (title.isBlank()) {
            throw JobValidationException("Title is required")
        }
        if (description.isBlank()) {
            throw JobValidationException("Description is required")
        }
        if (employmentType.isBlank()) {
            throw JobValidationException("Employment type is required")
        }
        validateEnumValue<EmploymentType>(employmentType, "Employment type")
        validateEnumValue<SalaryPeriod>(salaryPeriod, "Salary period")
        validateCountryCode(countryCode)
        validateSalaryRange(salaryMin, salaryMax)
        validateSkills(skills)
    }

    private fun validateSkills(skills: List<JobSkillCommand>) {
        skills.forEach {
            validateEnumValue<JobSkillRequirementLevel>(it.requirementLevel, "Skill requirement level")
        }
        validateSkillIds(skills.map { it.skillId })
    }

    private fun validateSkillIds(skillIds: List<UUID>) {
        if (skillIds.isEmpty()) return
        val duplicates = skillIds.groupBy { it }.filter { it.value.size > 1 }.keys
        if (duplicates.isNotEmpty()) {
            throw JobValidationException("Duplicate skill IDs: $duplicates")
        }
        val existing = skillRepository.findAllById(skillIds).map { it.id }.toSet()
        val missing = skillIds.filter { it !in existing }
        if (missing.isNotEmpty()) {
            throw SkillNotFoundException("Skills not found: $missing")
        }
    }

    private fun validateCountryCode(countryCode: String?) {
        val normalized = countryCode?.trim()?.takeIf(String::isNotEmpty) ?: return
        if (normalized.length != 2 || normalized.any { !it.isLetter() }) {
            throw JobValidationException("Country code must be ISO alpha-2 format (e.g. US, SK)")
        }
    }

    private fun validateSalaryRange(
        min: Int?,
        max: Int?,
    ) {
        if (min != null && min < 0) {
            throw JobValidationException("Salary min must be >= 0")
        }
        if (max != null && max < 0) {
            throw JobValidationException("Salary max must be >= 0")
        }
        if (min != null && max != null && max < min) {
            throw JobValidationException("Salary max must be >= salary min")
        }
    }

    private fun toJobDetail(
        savedJob: JobDbo,
        employerUserId: UUID,
    ): JobDetail {
        val job = jobRepository.findWithDetailsById(savedJob.id) ?: savedJob
        val skillsById = skillRepository.findAllById(job.jobSkills.map { it.skillId }).associate { it.id to it.name }
        val companyEmployers = companyEmployerRepository.findByEmployerUserId(employerUserId)
        return jobMapper.toJobDetail(job, employerUserId, skillsById, companyEmployers)
    }

    private inline fun <reified T : Enum<T>> validateEnumValue(
        value: String?,
        label: String,
    ) {
        val normalized = value?.trim()?.takeIf(String::isNotEmpty) ?: return
        if (enumValues<T>().none { it.name == normalized }) {
            throw JobValidationException("$label is invalid: $normalized")
        }
    }

    private data class MembershipWithRole(
        val role: String,
        val company: CompanyDbo,
    )
}
