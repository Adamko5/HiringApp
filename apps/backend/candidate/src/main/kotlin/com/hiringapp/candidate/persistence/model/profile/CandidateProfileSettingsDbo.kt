package com.hiringapp.candidate.persistence.model.profile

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
@Table(name = "candidate_profile_settings")
class CandidateProfileSettingsDbo protected constructor() {
    @Id
    @Column(name = "candidate_user_id", nullable = false, updatable = false)
    lateinit var candidateUserId: UUID
        protected set

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId
    @JoinColumn(name = "candidate_user_id", nullable = false)
    lateinit var candidateProfile: CandidateProfileDbo
        protected set

    @Column(name = "is_anonymous", nullable = false)
    var anonymous: Boolean = false
        protected set

    @Enumerated(EnumType.STRING)
    @Column(name = "profile_visibility", nullable = false, length = 40)
    lateinit var profileVisibility: CandidateProfileVisibility
        protected set

    @Column(nullable = false)
    var discoverable: Boolean = true
        protected set

    @Column(name = "allow_direct_messages", nullable = false)
    var allowDirectMessages: Boolean = true
        protected set

    @Column(name = "job_alerts_enabled", nullable = false)
    var jobAlertsEnabled: Boolean = true
        protected set

    @Column(name = "weekly_summary_enabled", nullable = false)
    var weeklySummaryEnabled: Boolean = true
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
        candidateProfile: CandidateProfileDbo,
        profileVisibility: CandidateProfileVisibility,
        anonymous: Boolean = false,
        discoverable: Boolean = true,
        allowDirectMessages: Boolean = true,
        jobAlertsEnabled: Boolean = true,
        weeklySummaryEnabled: Boolean = true,
        marketingEmailsEnabled: Boolean = false,
    ) : this() {
        this.candidateProfile = candidateProfile
        this.candidateUserId = candidateProfile.userId
        this.profileVisibility = profileVisibility
        this.anonymous = anonymous
        this.discoverable = discoverable
        this.allowDirectMessages = allowDirectMessages
        this.jobAlertsEnabled = jobAlertsEnabled
        this.weeklySummaryEnabled = weeklySummaryEnabled
        this.marketingEmailsEnabled = marketingEmailsEnabled
    }

    fun updateSettings(
        anonymous: Boolean,
        profileVisibility: CandidateProfileVisibility,
        discoverable: Boolean,
        allowDirectMessages: Boolean,
        jobAlertsEnabled: Boolean,
        weeklySummaryEnabled: Boolean,
        marketingEmailsEnabled: Boolean,
    ) {
        this.anonymous = anonymous
        this.profileVisibility = profileVisibility
        this.discoverable = discoverable
        this.allowDirectMessages = allowDirectMessages
        this.jobAlertsEnabled = jobAlertsEnabled
        this.weeklySummaryEnabled = weeklySummaryEnabled
        this.marketingEmailsEnabled = marketingEmailsEnabled
    }

    @PrePersist
    fun onCreate() {
        val now = Instant.now()

        if (!::candidateUserId.isInitialized) {
            candidateUserId = candidateProfile.userId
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
