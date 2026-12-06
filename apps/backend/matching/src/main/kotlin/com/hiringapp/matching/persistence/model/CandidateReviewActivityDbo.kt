package com.hiringapp.matching.persistence.model

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.Id
import jakarta.persistence.PrePersist
import jakarta.persistence.Table
import org.hibernate.annotations.ColumnTransformer
import org.hibernate.annotations.JdbcTypeCode
import org.hibernate.type.SqlTypes
import java.time.Instant
import java.util.UUID

@Entity
@Table(name = "candidate_review_activities")
class CandidateReviewActivityDbo protected constructor() {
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

    @Enumerated(EnumType.STRING)
    @Column(name = "actor_type", nullable = false, updatable = false, length = 20)
    lateinit var actorType: ActorType
        protected set

    @Column(name = "actor_user_id", updatable = false)
    var actorUserId: UUID? = null
        protected set

    @Enumerated(EnumType.STRING)
    @Column(name = "activity_type", nullable = false, updatable = false, length = 32)
    lateinit var activityType: ReviewActivityType
        protected set

    @Column(name = "payload_version", nullable = false, updatable = false)
    var payloadVersion: Int = 1
        protected set

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "payload", nullable = false, updatable = false, columnDefinition = "jsonb")
    @ColumnTransformer(write = "?::jsonb")
    var payload: String = "{}"
        protected set

    @Column(name = "occurred_at", nullable = false, updatable = false)
    lateinit var occurredAt: Instant
        protected set

    @Column(name = "created_at", nullable = false, updatable = false)
    lateinit var createdAt: Instant
        protected set

    constructor(
        review: CandidateReviewDbo,
        actorType: ActorType,
        activityType: ReviewActivityType,
        actorUserId: UUID? = null,
        payloadVersion: Int = 1,
        payload: String = "{}",
        occurredAt: Instant = Instant.now(),
    ) : this() {
        this.id = UUID.randomUUID()
        this.reviewId = review.id
        this.companyId = review.companyId
        this.jobId = review.jobId
        this.candidateUserId = review.candidateUserId
        this.actorType = actorType
        this.activityType = activityType
        this.actorUserId = actorUserId
        this.payloadVersion = payloadVersion
        this.payload = payload
        this.occurredAt = occurredAt
    }

    @PrePersist
    fun onCreate() {
        val now = Instant.now()
        if (!::occurredAt.isInitialized) {
            occurredAt = now
        }
        if (!::createdAt.isInitialized) {
            createdAt = now
        }
    }
}
