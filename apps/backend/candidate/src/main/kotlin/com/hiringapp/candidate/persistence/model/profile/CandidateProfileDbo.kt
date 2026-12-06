package com.hiringapp.candidate.persistence.model.profile

import jakarta.persistence.CascadeType
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.FetchType
import jakarta.persistence.Id
import jakarta.persistence.OneToMany
import jakarta.persistence.OneToOne
import jakarta.persistence.OrderBy
import jakarta.persistence.PrePersist
import jakarta.persistence.PreUpdate
import jakarta.persistence.Table
import java.time.Instant
import java.util.Locale
import java.util.UUID

@Entity
@Table(name = "candidate_profiles")
class CandidateProfileDbo protected constructor() {
    @Id
    @Column(name = "user_id", nullable = false, updatable = false)
    lateinit var userId: UUID
        protected set

    @Column(name = "full_name", nullable = false, length = 150)
    lateinit var fullName: String
        protected set

    @Column(length = 160)
    var headline: String? = null
        protected set

    @Column(columnDefinition = "TEXT")
    var summary: String? = null
        protected set

    @Column(length = 120)
    var city: String? = null
        protected set

    @Column(name = "country_code", length = 2)
    var countryCode: String? = null
        protected set

    @Column(name = "primary_role_title", length = 120)
    var primaryRoleTitle: String? = null
        protected set

    @Column(name = "years_of_experience")
    var yearsOfExperience: Int? = null
        protected set

    @Column(name = "photo_file_id")
    var photoFileId: UUID? = null
        protected set

    @Column(name = "cv_file_id")
    var cvFileId: UUID? = null
        protected set

    @Enumerated(EnumType.STRING)
    @Column(name = "availability_status", nullable = false, length = 40)
    lateinit var availabilityStatus: CandidateAvailabilityStatus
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

    @OneToOne(mappedBy = "candidateProfile", fetch = FetchType.LAZY, cascade = [CascadeType.ALL], orphanRemoval = true)
    var settings: CandidateProfileSettingsDbo? = null
        protected set

    @OneToMany(mappedBy = "candidateProfile", fetch = FetchType.LAZY)
    @OrderBy("sortOrder ASC, startDate DESC")
    val previousRoles: MutableSet<CandidatePreviousRoleDbo> = linkedSetOf()

    @OneToMany(mappedBy = "candidateProfile", fetch = FetchType.LAZY)
    val skillLinks: MutableSet<CandidateSkillDbo> = linkedSetOf()

    constructor(
        userId: UUID,
        fullName: String,
        availabilityStatus: CandidateAvailabilityStatus,
        headline: String? = null,
        summary: String? = null,
        city: String? = null,
        countryCode: String? = null,
        primaryRoleTitle: String? = null,
        yearsOfExperience: Int? = null,
        photoFileId: UUID? = null,
        cvFileId: UUID? = null,
    ) : this() {
        this.userId = userId
        this.fullName = fullName
        this.availabilityStatus = availabilityStatus
        this.headline = headline
        this.summary = summary
        this.city = city
        this.countryCode = countryCode
        this.primaryRoleTitle = primaryRoleTitle
        this.yearsOfExperience = yearsOfExperience
        this.photoFileId = photoFileId
        this.cvFileId = cvFileId
    }

    fun updateProfile(
        fullName: String,
        headline: String?,
        summary: String?,
        city: String?,
        countryCode: String?,
        primaryRoleTitle: String?,
        yearsOfExperience: Int?,
        photoFileId: UUID?,
        cvFileId: UUID?,
        availabilityStatus: CandidateAvailabilityStatus,
    ) {
        this.fullName = fullName.trim()
        this.headline = headline?.trim()?.takeIf(String::isNotEmpty)
        this.summary = summary?.trim()?.takeIf(String::isNotEmpty)
        this.city = city?.trim()?.takeIf(String::isNotEmpty)
        this.countryCode =
            countryCode
                ?.trim()
                ?.uppercase(Locale.ROOT)
                ?.takeIf(String::isNotEmpty)
        this.primaryRoleTitle = primaryRoleTitle?.trim()?.takeIf(String::isNotEmpty)
        this.yearsOfExperience = yearsOfExperience
        this.photoFileId = photoFileId
        this.cvFileId = cvFileId
        this.availabilityStatus = availabilityStatus
    }

    fun attachSettings(settings: CandidateProfileSettingsDbo) {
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
