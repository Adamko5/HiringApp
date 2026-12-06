package com.hiringapp.candidate.persistence.model.profile

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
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
@Table(name = "candidate_previous_roles")
class CandidatePreviousRoleDbo protected constructor() {
    @Id
    @Column(nullable = false, updatable = false)
    lateinit var id: UUID
        protected set

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "candidate_user_id", nullable = false)
    lateinit var candidateProfile: CandidateProfileDbo
        protected set

    @Column(name = "company_name", nullable = false, length = 150)
    lateinit var companyName: String
        protected set

    @Column(name = "job_title", nullable = false, length = 120)
    lateinit var jobTitle: String
        protected set

    @Enumerated(EnumType.STRING)
    @Column(name = "employment_type", nullable = false, length = 40)
    lateinit var employmentType: CandidateEmploymentType
        protected set

    @Column(name = "start_date", nullable = false)
    lateinit var startDate: LocalDate
        protected set

    @Column(name = "end_date")
    var endDate: LocalDate? = null
        protected set

    @Column(columnDefinition = "TEXT")
    var description: String? = null
        protected set

    @Column(name = "sort_order", nullable = false)
    var sortOrder: Int = 0
        protected set

    @Column(name = "created_at", nullable = false, updatable = false)
    lateinit var createdAt: Instant
        protected set

    @Column(name = "updated_at", nullable = false)
    lateinit var updatedAt: Instant
        protected set

    @OneToMany(mappedBy = "previousRole", fetch = FetchType.LAZY)
    val skillLinks: MutableSet<CandidatePreviousRoleSkillDbo> = linkedSetOf()

    constructor(
        id: UUID,
        candidateProfile: CandidateProfileDbo,
        companyName: String,
        jobTitle: String,
        employmentType: CandidateEmploymentType,
        startDate: LocalDate,
        endDate: LocalDate? = null,
        description: String? = null,
        sortOrder: Int = 0,
    ) : this() {
        this.id = id
        this.candidateProfile = candidateProfile
        this.companyName = companyName
        this.jobTitle = jobTitle
        this.employmentType = employmentType
        this.startDate = startDate
        this.endDate = endDate
        this.description = description
        this.sortOrder = sortOrder
    }

    fun updateRole(
        companyName: String,
        jobTitle: String,
        employmentType: CandidateEmploymentType,
        startDate: LocalDate,
        endDate: LocalDate?,
        description: String?,
        sortOrder: Int,
    ) {
        this.companyName = companyName.trim()
        this.jobTitle = jobTitle.trim()
        this.employmentType = employmentType
        this.startDate = startDate
        this.endDate = endDate
        this.description = description?.trim()?.takeIf(String::isNotEmpty)
        this.sortOrder = sortOrder
    }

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
