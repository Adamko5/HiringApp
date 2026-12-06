package com.hiringapp.matching.persistence.model

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.Id
import jakarta.persistence.PrePersist
import jakarta.persistence.PreUpdate
import jakarta.persistence.Table
import jakarta.persistence.Version
import java.time.Instant
import java.util.UUID

@Entity
@Table(name = "candidate_review_invitations")
class CandidateReviewInvitationDbo protected constructor() {
    @Id
    @Column(name = "id", nullable = false, updatable = false)
    lateinit var id: UUID
        protected set

    @Column(name = "review_id", nullable = false, updatable = false)
    lateinit var reviewId: UUID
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

    @Column(name = "employer_user_id", nullable = false, updatable = false)
    lateinit var employerUserId: UUID
        protected set

    @Column(name = "message", columnDefinition = "TEXT")
    var message: String? = null
        protected set

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    var status: InvitationStatus = InvitationStatus.PENDING

    @Version
    @Column(name = "version", nullable = false)
    var version: Long = 1
        protected set

    @Column(name = "created_at", nullable = false, updatable = false)
    lateinit var createdAt: Instant
        protected set

    @Column(name = "updated_at", nullable = false)
    lateinit var updatedAt: Instant
        protected set

    constructor(
        review: CandidateReviewDbo,
        employerUserId: UUID,
        message: String? = null,
    ) : this() {
        this.id = UUID.randomUUID()
        this.reviewId = review.id
        this.companyId = review.companyId
        this.jobId = review.jobId
        this.candidateUserId = review.candidateUserId
        this.employerUserId = employerUserId
        this.message = message?.trim()?.takeIf { it.isNotBlank() }
    }

    fun accept() {
        this.status = InvitationStatus.ACCEPTED
    }

    fun decline() {
        this.status = InvitationStatus.DECLINED
    }

    fun cancel() {
        this.status = InvitationStatus.CANCELLED
    }

    fun isPending(): Boolean = status == InvitationStatus.PENDING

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