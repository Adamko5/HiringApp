package com.hiringapp.employer.persistence.model.job

import jakarta.persistence.CascadeType
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.OneToMany
import jakarta.persistence.PrePersist
import jakarta.persistence.PreUpdate
import jakarta.persistence.Table
import java.time.Instant
import java.time.LocalDate
import java.util.UUID

@Entity
@Table(name = "jobs")
class JobDbo protected constructor() {
    @Id
    @Column(nullable = false, updatable = false)
    lateinit var id: UUID
        protected set

    @Column(name = "company_id", nullable = false)
    lateinit var companyId: UUID
        protected set

    @Column(nullable = false, length = 200)
    lateinit var title: String
        protected set

    @Column(nullable = false)
    lateinit var description: String
        protected set

    @Column
    var requirements: String? = null
        protected set

    @Column
    var responsibilities: String? = null
        protected set

    @Column(name = "employment_type", nullable = false, length = 40)
    lateinit var employmentType: String
        protected set

    @Column(length = 120)
    var location: String? = null
        protected set

    @Column(name = "country_code", length = 2)
    var countryCode: String? = null
        protected set

    @Column(name = "remote_allowed", nullable = false)
    var remoteAllowed: Boolean = false
        protected set

    @Column(name = "salary_currency", length = 40)
    var salaryCurrency: String? = null
        protected set

    @Column(name = "salary_min")
    var salaryMin: Int? = null
        protected set

    @Column(name = "salary_max")
    var salaryMax: Int? = null
        protected set

    @Column(name = "salary_period", length = 40)
    var salaryPeriod: String? = null
        protected set

    @Column(nullable = false, length = 40)
    lateinit var status: String
        protected set

    @Column(name = "expires_at")
    var expiresAt: LocalDate? = null
        protected set

    @Column(name = "created_at", nullable = false, updatable = false)
    lateinit var createdAt: Instant
        protected set

    @Column(name = "updated_at", nullable = false)
    lateinit var updatedAt: Instant
        protected set

    @Column(name = "published_at")
    var publishedAt: Instant? = null
        protected set

    @Column(name = "closed_at")
    var closedAt: Instant? = null
        protected set

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id", insertable = false, updatable = false)
    lateinit var company: CompanyDbo
        protected set

    @OneToMany(mappedBy = "job", fetch = FetchType.LAZY, cascade = [CascadeType.ALL], orphanRemoval = true)
    var jobSkills: MutableList<JobSkillDbo> = mutableListOf()
        protected set

    @OneToMany(mappedBy = "job", fetch = FetchType.LAZY, cascade = [CascadeType.ALL], orphanRemoval = true)
    var jobManagers: MutableList<JobManagerDbo> = mutableListOf()
        protected set

    constructor(
        id: UUID,
        companyId: UUID,
        title: String,
        description: String,
        employmentType: String,
    ) : this() {
        this.id = id
        this.companyId = companyId
        this.title = title
        this.description = description
        this.employmentType = employmentType
        this.status = JobStatus.DRAFT.name
    }

    fun updateDetails(
        title: String,
        description: String,
        requirements: String?,
        responsibilities: String?,
        employmentType: String,
        location: String?,
        countryCode: String?,
        remoteAllowed: Boolean,
        salaryCurrency: String?,
        salaryMin: Int?,
        salaryMax: Int?,
        salaryPeriod: String?,
        expiresAt: LocalDate?,
    ) {
        this.title = title.trim()
        this.description = description.trim()
        this.requirements = requirements?.trim()?.takeIf(String::isNotEmpty)
        this.responsibilities = responsibilities?.trim()?.takeIf(String::isNotEmpty)
        this.employmentType = employmentType
        this.location = location?.trim()?.takeIf(String::isNotEmpty)
        this.countryCode = countryCode?.trim()?.takeIf(String::isNotEmpty)?.uppercase()
        this.remoteAllowed = remoteAllowed
        this.salaryCurrency = salaryCurrency?.trim()?.takeIf(String::isNotEmpty)
        this.salaryMin = salaryMin
        this.salaryMax = salaryMax
        this.salaryPeriod = salaryPeriod
        this.expiresAt = expiresAt
    }

    fun replaceSkills(skills: List<JobSkillDbo>) {
        jobSkills.clear()
        jobSkills.addAll(skills)
    }

    fun addManager(manager: JobManagerDbo) {
        if (jobManagers.none { it.employerUserId == manager.employerUserId }) {
            jobManagers.add(manager)
        }
    }

    fun attachCompany(company: CompanyDbo) {
        this.company = company
    }

    fun publish(now: Instant = Instant.now()) {
        status = JobStatus.PUBLISHED.name
        if (publishedAt == null) {
            publishedAt = now
        }
    }

    fun close(now: Instant = Instant.now()) {
        status = JobStatus.CLOSED.name
        closedAt = now
    }

    fun archive() {
        status = JobStatus.ARCHIVED.name
    }

    val isDraft: Boolean get() = status == JobStatus.DRAFT.name
    val isPublished: Boolean get() = status == JobStatus.PUBLISHED.name
    val isClosed: Boolean get() = status == JobStatus.CLOSED.name
    val isArchived: Boolean get() = status == JobStatus.ARCHIVED.name

    @PrePersist
    fun onCreate() {
        val now = Instant.now()
        if (!::createdAt.isInitialized) {
            createdAt = now
        }
        if (!::updatedAt.isInitialized) {
            updatedAt = now
        }
    }

    @PreUpdate
    fun onUpdate() {
        updatedAt = Instant.now()
    }
}
