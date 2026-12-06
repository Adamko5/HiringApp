package com.hiringapp.matching.persistence.model

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.IdClass
import jakarta.persistence.PrePersist
import jakarta.persistence.Table
import java.time.Instant
import java.util.UUID

@Entity
@IdClass(SavedCandidateId::class)
@Table(name = "saved_candidates")
class SavedCandidateDbo protected constructor() {
    @Id
    @Column(name = "employer_user_id", nullable = false, updatable = false)
    lateinit var employerUserId: UUID
        protected set

    @Id
    @Column(name = "job_id", nullable = false, updatable = false)
    lateinit var jobId: UUID
        protected set

    @Id
    @Column(name = "candidate_user_id", nullable = false, updatable = false)
    lateinit var candidateUserId: UUID
        protected set

    @Column(name = "created_at", nullable = false, updatable = false)
    lateinit var createdAt: Instant
        protected set

    constructor(
        employerUserId: UUID,
        jobId: UUID,
        candidateUserId: UUID,
    ) : this() {
        this.employerUserId = employerUserId
        this.jobId = jobId
        this.candidateUserId = candidateUserId
    }

    @PrePersist
    fun onCreate() {
        if (!::createdAt.isInitialized) {
            createdAt = Instant.now()
        }
    }
}
