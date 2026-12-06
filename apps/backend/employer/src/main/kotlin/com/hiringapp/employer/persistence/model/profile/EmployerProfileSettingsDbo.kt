package com.hiringapp.employer.persistence.model.profile

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.FetchType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.MapsId
import jakarta.persistence.OneToOne
import jakarta.persistence.PrePersist
import jakarta.persistence.PreUpdate
import jakarta.persistence.Table
import java.time.Instant
import java.util.UUID

@Entity
@Table(name = "employer_profile_settings")
class EmployerProfileSettingsDbo protected constructor() {
    @Id
    @Column(name = "employer_user_id", nullable = false, updatable = false)
    lateinit var employerUserId: UUID
        protected set

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId
    @JoinColumn(name = "employer_user_id", nullable = false)
    lateinit var employerProfile: EmployerProfileDbo
        protected set

    @Enumerated(EnumType.STRING)
    @Column(name = "profile_visibility", nullable = false, length = 40)
    lateinit var profileVisibility: EmployerProfileVisibility
        protected set

    @Column(nullable = false)
    var discoverable: Boolean = true
        protected set

    @Column(name = "allow_direct_messages", nullable = false)
    var allowDirectMessages: Boolean = true
        protected set

    @Column(name = "candidate_interest_alerts", nullable = false)
    var candidateInterestAlerts: Boolean = true
        protected set

    @Column(name = "new_match_alerts", nullable = false)
    var newMatchAlerts: Boolean = true
        protected set

    @Column(name = "weekly_digest_enabled", nullable = false)
    var weeklyDigestEnabled: Boolean = true
        protected set

    @Column(name = "marketing_emails_enabled", nullable = false)
    var marketingEmailsEnabled: Boolean = false
        protected set

    @Column(name = "created_at", nullable = false, updatable = false)
    lateinit var createdAt: Instant
        protected set

    @Column(name = "updated_at", nullable = false)
    lateinit var updatedAt: Instant
        protected set

    constructor(
        employerProfile: EmployerProfileDbo,
        profileVisibility: EmployerProfileVisibility,
        discoverable: Boolean = true,
        allowDirectMessages: Boolean = true,
        candidateInterestAlerts: Boolean = true,
        newMatchAlerts: Boolean = true,
        weeklyDigestEnabled: Boolean = true,
        marketingEmailsEnabled: Boolean = false,
    ) : this() {
        this.employerProfile = employerProfile
        this.employerUserId = employerProfile.userId
        this.profileVisibility = profileVisibility
        this.discoverable = discoverable
        this.allowDirectMessages = allowDirectMessages
        this.candidateInterestAlerts = candidateInterestAlerts
        this.newMatchAlerts = newMatchAlerts
        this.weeklyDigestEnabled = weeklyDigestEnabled
        this.marketingEmailsEnabled = marketingEmailsEnabled
    }

    fun updateSettings(
        profileVisibility: EmployerProfileVisibility,
        discoverable: Boolean,
        allowDirectMessages: Boolean,
        candidateInterestAlerts: Boolean,
        newMatchAlerts: Boolean,
        weeklyDigestEnabled: Boolean,
        marketingEmailsEnabled: Boolean,
    ) {
        this.profileVisibility = profileVisibility
        this.discoverable = discoverable
        this.allowDirectMessages = allowDirectMessages
        this.candidateInterestAlerts = candidateInterestAlerts
        this.newMatchAlerts = newMatchAlerts
        this.weeklyDigestEnabled = weeklyDigestEnabled
        this.marketingEmailsEnabled = marketingEmailsEnabled
    }

    @PrePersist
    fun onCreate() {
        val now = Instant.now()

        if (!::employerUserId.isInitialized) {
            employerUserId = employerProfile.userId
        }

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
