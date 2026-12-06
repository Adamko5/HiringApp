package com.hiringapp.employer.service.impl.job

import com.hiringapp.employer.exception.job.CompanyAccessDeniedException
import com.hiringapp.employer.exception.job.JobValidationException
import com.hiringapp.employer.exception.job.SkillNotFoundException
import com.hiringapp.employer.mapper.job.EmployerJobMapper
import com.hiringapp.employer.persistence.model.job.CompanyDbo
import com.hiringapp.employer.persistence.model.job.CompanyEmployerDbo
import com.hiringapp.employer.persistence.model.job.CompanyVerificationStatus
import com.hiringapp.employer.persistence.model.job.JobDbo
import com.hiringapp.employer.persistence.model.job.JobSkillDbo
import com.hiringapp.employer.persistence.model.job.SkillDbo
import com.hiringapp.employer.persistence.repository.job.CompanyEmployerRepository
import com.hiringapp.employer.persistence.repository.job.CompanyRepository
import com.hiringapp.employer.persistence.repository.job.EmployerSkillRepository
import com.hiringapp.employer.persistence.repository.job.JobRepository
import com.hiringapp.employer.service.job.CreateJobCommand
import com.hiringapp.employer.service.job.JobSkillCommand
import com.hiringapp.employer.service.job.UpdateJobCommand
import com.hiringapp.employer.service.job.WorkspaceState
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.ArgumentMatchers.any
import org.mockito.Mock
import org.mockito.Mockito.verify
import org.mockito.Mockito.`when`
import org.mockito.junit.jupiter.MockitoExtension
import java.lang.reflect.Field
import java.time.Instant
import java.util.UUID

@ExtendWith(MockitoExtension::class)
class EmployerJobServiceImplTest {
    @Mock
    private lateinit var companyRepository: CompanyRepository

    @Mock
    private lateinit var companyEmployerRepository: CompanyEmployerRepository

    @Mock
    private lateinit var jobRepository: JobRepository

    @Mock
    private lateinit var skillRepository: EmployerSkillRepository

    private lateinit var service: EmployerJobServiceImpl

    private val employerId = UUID.fromString("00000000-0000-0000-0000-000000000001")
    private val otherEmployerId = UUID.fromString("00000000-0000-0000-0000-000000000002")
    private val companyId = UUID.fromString("00000000-0000-0000-0000-000000000010")
    private val jobId = UUID.fromString("00000000-0000-0000-0000-000000000100")
    private val skillId = UUID.fromString("00000000-0000-0000-0000-000000001000")

    @BeforeEach
    fun setUp() {
        service =
            EmployerJobServiceImpl(
                companyRepository = companyRepository,
                companyEmployerRepository = companyEmployerRepository,
                jobRepository = jobRepository,
                skillRepository = skillRepository,
                jobMapper = EmployerJobMapper(),
            )
    }

    @Test
    fun `readJobWorkspace returns ready state and visible jobs`() {
        val company = company()
        val membership = membership(company, "ADMIN")
        val job = draftJob(company)
        job.addManager(EmployerJobMapper().toJobManagerDbo(job.id, employerId))
        timestamp(job)

        `when`(companyEmployerRepository.findByEmployerUserId(employerId)).thenReturn(listOf(membership))
        `when`(jobRepository.findActiveByCompanyIds(listOf(companyId))).thenReturn(listOf(job))

        val workspace = service.readJobWorkspace(employerId)

        assertEquals(WorkspaceState.Ready, workspace.state)
        assertEquals(1, workspace.activeJobCount)
        assertEquals(jobId, workspace.activeJobs.single().jobId)
        assertTrue(workspace.activeJobs.single().canEdit)
    }

    @Test
    fun `readJobWorkspace returns viewer state while still listing visible jobs`() {
        val company = company()
        val membership = membership(company, "VIEWER")
        val job = draftJob(company)
        timestamp(job)

        `when`(companyEmployerRepository.findByEmployerUserId(employerId)).thenReturn(listOf(membership))
        `when`(jobRepository.findActiveByCompanyIds(listOf(companyId))).thenReturn(listOf(job))

        val workspace = service.readJobWorkspace(employerId)

        assertEquals(WorkspaceState.ViewerOnly, workspace.state)
        assertEquals(1, workspace.activeJobCount)
        assertTrue(!workspace.activeJobs.single().canEdit)
    }

    @Test
    fun `createJob as admin saves draft and assigns creator as manager`() {
        val company = company()
        val membership = membership(company, "ADMIN")

        `when`(companyRepository.findByIdAndDeletedAtIsNull(companyId)).thenReturn(company)
        `when`(companyEmployerRepository.findByCompanyIdAndEmployerUserId(companyId, employerId)).thenReturn(membership)
        `when`(companyEmployerRepository.findByEmployerUserId(employerId)).thenReturn(listOf(membership))
        `when`(skillRepository.findAllById(listOf(skillId))).thenReturn(listOf(skill()))
        `when`(jobRepository.save(any(JobDbo::class.java))).thenAnswer {
            (it.arguments[0] as JobDbo).also { job ->
                attachCompany(job, company)
                timestamp(job)
            }
        }

        val detail = service.createJob(employerId, createCommand())

        assertEquals("DRAFT", detail.status)
        assertEquals(employerId, detail.managers.single().employerUserId)
        assertEquals(skillId, detail.skills.single().skillId)
        verify(jobRepository).save(any(JobDbo::class.java))
    }

    @Test
    fun `createJob rejects viewer role before saving`() {
        val company = company()

        `when`(companyRepository.findByIdAndDeletedAtIsNull(companyId)).thenReturn(company)
        `when`(companyEmployerRepository.findByCompanyIdAndEmployerUserId(companyId, employerId))
            .thenReturn(membership(company, "VIEWER"))

        assertThrows(CompanyAccessDeniedException::class.java) {
            service.createJob(employerId, createCommand())
        }
    }

    @Test
    fun `createJob rejects missing skills`() {
        val company = company()

        `when`(companyRepository.findByIdAndDeletedAtIsNull(companyId)).thenReturn(company)
        `when`(companyEmployerRepository.findByCompanyIdAndEmployerUserId(companyId, employerId))
            .thenReturn(membership(company, "ADMIN"))
        `when`(skillRepository.findAllById(listOf(skillId))).thenReturn(emptyList())

        assertThrows(SkillNotFoundException::class.java) {
            service.createJob(employerId, createCommand())
        }
    }

    @Test
    fun `updateJob rejects duplicate skills`() {
        val company = company()
        val job = draftJob(company)
        job.addManager(EmployerJobMapper().toJobManagerDbo(job.id, employerId))

        `when`(companyEmployerRepository.findByEmployerUserId(employerId)).thenReturn(listOf(membership(company, "ADMIN")))
        `when`(companyEmployerRepository.findByCompanyIdAndEmployerUserId(companyId, employerId))
            .thenReturn(membership(company, "ADMIN"))
        `when`(jobRepository.findByCompanyIdsAndId(listOf(companyId), jobId)).thenReturn(job)

        assertThrows(JobValidationException::class.java) {
            service.updateJob(
                employerId,
                jobId,
                updateCommand(skills = listOf(JobSkillCommand(skillId, "REQUIRED"), JobSkillCommand(skillId, "PREFERRED"))),
            )
        }
    }

    @Test
    fun `updateJob rejects member who is not assigned manager`() {
        val company = company()
        val job = draftJob(company)
        job.addManager(EmployerJobMapper().toJobManagerDbo(job.id, otherEmployerId))

        `when`(companyEmployerRepository.findByEmployerUserId(employerId)).thenReturn(listOf(membership(company, "MEMBER")))
        `when`(companyEmployerRepository.findByCompanyIdAndEmployerUserId(companyId, employerId))
            .thenReturn(membership(company, "MEMBER"))
        `when`(jobRepository.findByCompanyIdsAndId(listOf(companyId), jobId)).thenReturn(job)

        assertThrows(com.hiringapp.employer.exception.job.JobAccessDeniedException::class.java) {
            service.updateJob(employerId, jobId, updateCommand())
        }
    }

    @Test
    fun `publishJob allows unverified company`() {
        val company = company(CompanyVerificationStatus.PENDING.name)
        val job = draftJob(company)
        job.jobSkills.add(JobSkillDbo(jobId, skillId, "REQUIRED"))
        job.addManager(EmployerJobMapper().toJobManagerDbo(job.id, employerId))
        timestamp(job)

        `when`(companyEmployerRepository.findByEmployerUserId(employerId)).thenReturn(listOf(membership(company, "ADMIN")))
        `when`(companyEmployerRepository.findByCompanyIdAndEmployerUserId(companyId, employerId))
            .thenReturn(membership(company, "ADMIN"))
        `when`(jobRepository.findByCompanyIdsAndId(listOf(companyId), jobId)).thenReturn(job)
        `when`(jobRepository.save(job)).thenReturn(job)
        `when`(jobRepository.findWithDetailsById(jobId)).thenReturn(job)
        `when`(skillRepository.findAllById(listOf(skillId))).thenReturn(listOf(skill()))

        val detail = service.publishJob(employerId, jobId)

        assertEquals("PUBLISHED", detail.status)
    }

    @Test
    fun `publishJob requires at least one required skill`() {
        val company = company()
        val job = draftJob(company)
        job.jobSkills.add(JobSkillDbo(jobId, skillId, "PREFERRED"))
        job.addManager(EmployerJobMapper().toJobManagerDbo(job.id, employerId))

        `when`(companyEmployerRepository.findByEmployerUserId(employerId)).thenReturn(listOf(membership(company, "ADMIN")))
        `when`(companyEmployerRepository.findByCompanyIdAndEmployerUserId(companyId, employerId))
            .thenReturn(membership(company, "ADMIN"))
        `when`(jobRepository.findByCompanyIdsAndId(listOf(companyId), jobId)).thenReturn(job)

        assertThrows(JobValidationException::class.java) {
            service.publishJob(employerId, jobId)
        }
    }

    @Test
    fun `publishJob succeeds for ready draft`() {
        val company = company()
        val membership = membership(company, "ADMIN")
        val job = draftJob(company)
        job.jobSkills.add(JobSkillDbo(jobId, skillId, "REQUIRED"))
        job.addManager(EmployerJobMapper().toJobManagerDbo(job.id, employerId))
        timestamp(job)

        `when`(companyEmployerRepository.findByEmployerUserId(employerId)).thenReturn(listOf(membership))
        `when`(companyEmployerRepository.findByCompanyIdAndEmployerUserId(companyId, employerId)).thenReturn(membership)
        `when`(jobRepository.findByCompanyIdsAndId(listOf(companyId), jobId)).thenReturn(job)
        `when`(jobRepository.save(job)).thenReturn(job)
        `when`(jobRepository.findWithDetailsById(jobId)).thenReturn(job)
        `when`(skillRepository.findAllById(listOf(skillId))).thenReturn(listOf(skill()))

        val detail = service.publishJob(employerId, jobId)

        assertEquals("PUBLISHED", detail.status)
        assertTrue(detail.allowedActions.canClose)
    }

    @Test
    fun `searchSkills ignores one character queries`() {
        val results = service.searchSkills("j")

        assertTrue(results.isEmpty())
    }

    private fun createCommand(): CreateJobCommand =
        CreateJobCommand(
            companyId = companyId,
            title = "Backend Engineer",
            description = "Build reliable services",
            requirements = null,
            responsibilities = null,
            employmentType = "FULL_TIME",
            location = "Bratislava",
            countryCode = "SK",
            remoteAllowed = false,
            salaryCurrency = "EUR",
            salaryMin = 2000,
            salaryMax = 4000,
            salaryPeriod = "MONTHLY",
            expiresAt = null,
            skills = listOf(JobSkillCommand(skillId, "REQUIRED")),
        )

    private fun updateCommand(skills: List<JobSkillCommand> = listOf(JobSkillCommand(skillId, "REQUIRED"))): UpdateJobCommand =
        UpdateJobCommand(
            title = "Backend Engineer",
            description = "Build reliable services",
            requirements = null,
            responsibilities = null,
            employmentType = "FULL_TIME",
            location = "Bratislava",
            countryCode = "SK",
            remoteAllowed = false,
            salaryCurrency = "EUR",
            salaryMin = 2000,
            salaryMax = 4000,
            salaryPeriod = "MONTHLY",
            expiresAt = null,
            skills = skills,
        )

    private fun draftJob(company: CompanyDbo): JobDbo =
        JobDbo(
            id = jobId,
            companyId = companyId,
            title = "Backend Engineer",
            description = "Build reliable services",
            employmentType = "FULL_TIME",
        ).also {
            it.updateDetails(
                title = "Backend Engineer",
                description = "Build reliable services",
                requirements = null,
                responsibilities = null,
                employmentType = "FULL_TIME",
                location = "Bratislava",
                countryCode = "SK",
                remoteAllowed = false,
                salaryCurrency = "EUR",
                salaryMin = 2000,
                salaryMax = 4000,
                salaryPeriod = "MONTHLY",
                expiresAt = null,
            )
            attachCompany(it, company)
        }

    private fun company(verificationStatus: String = CompanyVerificationStatus.VERIFIED.name): CompanyDbo =
        newInstance<CompanyDbo>().also {
            setField(it, "id", companyId)
            setField(it, "companyName", "Hiring App Ltd")
            setField(it, "verificationStatus", verificationStatus)
            timestamp(it)
        }

    private fun membership(
        company: CompanyDbo,
        role: String,
    ): CompanyEmployerDbo =
        CompanyEmployerDbo(companyId, employerId, role).also {
            setField(it, "company", company)
            setField(it, "joinedAt", Instant.parse("2026-01-01T00:00:00Z"))
        }

    private fun skill(): SkillDbo =
        newInstance<SkillDbo>().also {
            setField(it, "id", skillId)
            setField(it, "name", "Kotlin")
            setField(it, "createdAt", Instant.parse("2026-01-01T00:00:00Z"))
        }

    private fun attachCompany(
        job: JobDbo,
        company: CompanyDbo,
    ) {
        setField(job, "company", company)
    }

    private fun timestamp(job: JobDbo) {
        job.onCreate()
        job.jobSkills.forEach { it.onCreate() }
        job.jobManagers.forEach { it.onCreate() }
    }

    private fun timestamp(company: CompanyDbo) {
        company.onCreate()
    }

    private inline fun <reified T : Any> newInstance(): T {
        val constructor = T::class.java.getDeclaredConstructor()
        constructor.isAccessible = true
        return constructor.newInstance()
    }

    private fun setField(
        target: Any,
        name: String,
        value: Any?,
    ) {
        val field = findField(target.javaClass, name)
        field.isAccessible = true
        field.set(target, value)
    }

    private fun findField(
        type: Class<*>,
        name: String,
    ): Field {
        var current: Class<*>? = type
        while (current != null) {
            try {
                return current.getDeclaredField(name)
            } catch (_: NoSuchFieldException) {
                current = current.superclass
            }
        }
        throw NoSuchFieldException(name)
    }
}
