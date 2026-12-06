package com.hiringapp.employer.persistence.model.job

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.PrePersist
import jakarta.persistence.PreUpdate
import jakarta.persistence.Table
import java.time.Instant
import java.util.Locale
import java.util.UUID

@Entity
@Table(name = "companies")
class CompanyDbo protected constructor() {
    @Id
    @Column(nullable = false, updatable = false)
    lateinit var id: UUID
        protected set

    @Column(name = "company_name", nullable = false, length = 200)
    lateinit var companyName: String
        protected set

    @Column
    var description: String? = null
        protected set

    @Column(length = 120)
    var website: String? = null
        protected set

    @Column(length = 120)
    var industry: String? = null
        protected set

    @Column(name = "size_range", length = 40)
    var sizeRange: String? = null
        protected set

    @Column(length = 120)
    var location: String? = null
        protected set

    @Column(name = "country_code", length = 2)
    var countryCode: String? = null
        protected set

    @Column(name = "logo_url", length = 120)
    var logoUrl: String? = null
        protected set

    @Column(length = 30)
    var phone: String? = null
        protected set

    @Column(name = "verification_status", nullable = false, length = 50)
    lateinit var verificationStatus: String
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

    val isDeleted: Boolean
        get() = deletedAt != null

    fun updateDetails(
        companyName: String?,
        description: String?,
        website: String?,
        industry: String?,
        sizeRange: String?,
        location: String?,
        countryCode: String?,
    ) {
        companyName?.let { this.companyName = it.trim() }
        description?.let { this.description = it.trim().takeIf(String::isNotEmpty) }
        website?.let { this.website = it.trim().takeIf(String::isNotEmpty) }
        industry?.let { this.industry = it.trim().takeIf(String::isNotEmpty) }
        sizeRange?.let { this.sizeRange = it.trim().takeIf(String::isNotEmpty) }
        location?.let { this.location = it.trim().takeIf(String::isNotEmpty) }
        countryCode?.let { this.countryCode = it.trim().uppercase(Locale.ROOT).takeIf(String::isNotEmpty) }
    }

    constructor(
        id: UUID,
        companyName: String,
        description: String? = null,
        website: String? = null,
        industry: String? = null,
        sizeRange: String? = null,
        location: String? = null,
        countryCode: String? = null,
        logoUrl: String? = null,
        phone: String? = null,
        verificationStatus: String = CompanyVerificationStatus.UNVERIFIED.name,
    ) : this() {
        this.id = id
        this.companyName = companyName.trim()
        this.description = description?.trim()?.takeIf(String::isNotEmpty)
        this.website = website?.trim()?.takeIf(String::isNotEmpty)
        this.industry = industry?.trim()?.takeIf(String::isNotEmpty)
        this.sizeRange = sizeRange?.trim()?.takeIf(String::isNotEmpty)
        this.location = location?.trim()?.takeIf(String::isNotEmpty)
        this.countryCode = countryCode?.trim()?.uppercase(Locale.ROOT)?.takeIf(String::isNotEmpty)
        this.logoUrl = logoUrl
        this.phone = phone
        this.verificationStatus = verificationStatus
    }

    val isVerified: Boolean
        get() = verificationStatus == CompanyVerificationStatus.VERIFIED.name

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
