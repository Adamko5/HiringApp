package com.hiringapp.matching.persistence.model

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.Id
import jakarta.persistence.PrePersist
import jakarta.persistence.Table
import java.time.Instant
import java.util.UUID

enum class DigestItemStatus { PENDING, CLAIMED, SENT, SKIPPED, FAILED }

@Entity
@Table(name = "candidate_interest_digest_items")
class CandidateInterestDigestItemDbo protected constructor() {
    @Id
    @Column(name = "id", nullable = false, updatable = false)
    lateinit var id: UUID
        protected set

    @Column(name = "interest_event_id", nullable = false, updatable = false)
    lateinit var interestEventId: UUID
        protected set

    @Column(name = "recipient_user_id", nullable = false, updatable = false)
    lateinit var recipientUserId: UUID
        protected set

    @Column(name = "company_id", nullable = false, updatable = false)
    lateinit var companyId: UUID
        protected set

    @Column(name = "job_id", nullable = false, updatable = false)
    lateinit var jobId: UUID
        protected set

    @Column(name = "candidate_user_id", nullable = false, updatable = false)
    lateinit var candidateUserId: UUID
        protected set

    @Column(name = "review_id", nullable = false, updatable = false)
    lateinit var reviewId: UUID
        protected set

    @Column(name = "source", nullable = false, updatable = false, length = 32)
    lateinit var source: String
        protected set

    @Column(name = "occurred_at", nullable = false, updatable = false)
    lateinit var occurredAt: Instant
        protected set

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 16)
    var status: DigestItemStatus = DigestItemStatus.PENDING

    @Column(name = "digest_window_start")
    var digestWindowStart: Instant? = null

    @Column(name = "digest_window_end")
    var digestWindowEnd: Instant? = null

    @Column(name = "claimed_at")
    var claimedAt: Instant? = null

    @Column(name = "sent_at")
    var sentAt: Instant? = null

    @Column(name = "created_at", nullable = false, updatable = false)
    lateinit var createdAt: Instant
        protected set

    constructor(
        interestEventId: UUID,
        recipientUserId: UUID,
        companyId: UUID,
        jobId: UUID,
        candidateUserId: UUID,
        reviewId: UUID,
        source: String,
    ) : this() {
        this.id = UUID.randomUUID()
        this.interestEventId = interestEventId
        this.recipientUserId = recipientUserId
        this.companyId = companyId
        this.jobId = jobId
        this.candidateUserId = candidateUserId
        this.reviewId = reviewId
        this.source = source
        this.occurredAt = Instant.now()
    }

    @PrePersist
    fun onCreate() {
        if (!::createdAt.isInitialized) createdAt = Instant.now()
        if (!::occurredAt.isInitialized) occurredAt = Instant.now()
    }
}