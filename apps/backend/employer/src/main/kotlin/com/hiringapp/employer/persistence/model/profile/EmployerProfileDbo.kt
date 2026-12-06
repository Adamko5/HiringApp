package com.hiringapp.employer.persistence.model.profile

import jakarta.persistence.CascadeType
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import jakarta.persistence.Id
import jakarta.persistence.OneToOne
import jakarta.persistence.PrePersist
import jakarta.persistence.PreUpdate
import jakarta.persistence.Table
import java.time.Instant
import java.util.UUID

@Entity
@Table(name = "employer_profiles")
class EmployerProfileDbo protected constructor() {
    @Id
    @Column(name = "user_id", nullable = false, updatable = false)
    lateinit var userId: UUID
        protected set

    @Column(name = "company_name", nullable = false, length = 200)
    lateinit var companyName: String
        protected set

    @Column(name = "recruiter_name", nullable = false, length = 150)
    lateinit var recruiterName: String
        protected set

    @Column(name = "job_title", length = 160)
    var jobTitle: String? = null
        protected set

    @Column(length = 120)
    var department: String? = null
        protected set

    @Column(length = 30)
    var phone: String? = null
        protected set

    @Column(length = 120)
    var location: String? = null
        protected set

    @Column(name = "created_at", nullable = false, updatable = false)
    lateinit var createdAt: Instant
        protected set

    @Column(name = "updated_at", nullable = false)
    lateinit var updatedAt: Instant
        protected set

    @Column(name = "deleted_at")
    var deletedAt: Instant? = null
        protected set

    @OneToOne(mappedBy = "employerProfile", fetch = FetchType.LAZY, cascade = [CascadeType.ALL], orphanRemoval = true)
    var settings: EmployerProfileSettingsDbo? = null
        protected set

    constructor(
        userId: UUID,
        companyName: String,
        recruiterName: String,
        jobTitle: String? = null,
        department: String? = null,
        phone: String? = null,
        location: String? = null,
    ) : this() {
        this.userId = userId
        this.companyName = companyName
        this.recruiterName = recruiterName
        this.jobTitle = jobTitle
        this.department = department
        this.phone = phone
        this.location = location
    }

    fun updateProfile(
        companyName: String,
        recruiterName: String,
        jobTitle: String?,
        department: String?,
        phone: String?,
        location: String?,
    ) {
        this.companyName = companyName.trim()
        this.recruiterName = recruiterName.trim()
        this.jobTitle = jobTitle?.trim()?.takeIf(String::isNotEmpty)
        this.department = department?.trim()?.takeIf(String::isNotEmpty)
        this.phone = phone?.trim()?.takeIf(String::isNotEmpty)
        this.location = location?.trim()?.takeIf(String::isNotEmpty)
    }

    fun attachSettings(settings: EmployerProfileSettingsDbo) {
        this.settings = settings
    }

    fun deactivate() {
        if (deletedAt == null) {
            deletedAt = Instant.now()
        }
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
