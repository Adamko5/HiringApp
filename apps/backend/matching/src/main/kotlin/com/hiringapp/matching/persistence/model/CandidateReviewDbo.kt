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
@Table(name = "candidate_reviews")
class CandidateReviewDbo protected constructor() {
    @Id
    @Column(name = "id", nullable = false, updatable = false)
    lateinit var id: UUID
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

    @Column(name = "shortlisted", nullable = false)
    var shortlisted: Boolean = false

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 32)
    lateinit var status: CandidateReviewStatus

    @Column(name = "assigned_employer_user_id")
    var assignedEmployerUserId: UUID? = null

    @Version
    @Column(name = "version", nullable = false)
    var version: Long = 1
        protected set

    @Column(name = "created_at", nullable = false, updatable = false)
    lateinit var createdAt: Instant
        protected set

    @Column(name = "last_activity_at", nullable = false)
    lateinit var lastActivityAt: Instant
        protected set

    @Column(name = "updated_at", nullable = false)
    lateinit var updatedAt: Instant
        protected set

    @Column(name = "deleted_at")
    var deletedAt: Instant? = null
        protected set

    constructor(
        companyId: UUID,
        jobId: UUID,
        candidateUserId: UUID,
        shortlisted: Boolean = false,
        status: CandidateReviewStatus = CandidateReviewStatus.REVIEWING,
    ) : this() {
        this.id = UUID.randomUUID()
        this.companyId = companyId
        this.jobId = jobId
        this.candidateUserId = candidateUserId
        this.shortlisted = shortlisted
        this.status = status
    }

    fun touchLastActivityAt() {
        this.lastActivityAt = Instant.now()
    }

    fun softDelete() {
        this.deletedAt = Instant.now()
    }

    fun isDeleted(): Boolean = deletedAt != null

    @PrePersist
    fun onCreate() {
        val now = Instant.now()
        if (!::createdAt.isInitialized) {
            createdAt = now
        }
        if (!::updatedAt.isInitialized) {
            updatedAt = now
        }
        if (!::lastActivityAt.isInitialized) {
            lastActivityAt = now
        }
    }

    @PreUpdate
    fun onUpdate() {
        updatedAt = Instant.now()
    }
}