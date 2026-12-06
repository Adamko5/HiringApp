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
@Table(name = "candidate_review_notes")
class CandidateReviewNoteDbo protected constructor() {
    @Id
    @Column(name = "id", nullable = false, updatable = false)
    lateinit var id: UUID
        protected set

    @Column(name = "review_id", nullable = false, updatable = false)
    lateinit var reviewId: UUID
        protected set

    @Column(name = "author_employer_user_id", nullable = false, updatable = false)
    lateinit var authorEmployerUserId: UUID
        protected set

    @Column(name = "updated_by_employer_user_id", nullable = false)
    lateinit var updatedByEmployerUserId: UUID
        protected set

    @Column(name = "body", nullable = false, columnDefinition = "TEXT")
    var body: String = ""
        protected set

    @Enumerated(EnumType.STRING)
    @Column(name = "visibility", nullable = false, length = 40)
    var visibility: NoteVisibility = NoteVisibility.TEAM_INTERNAL
        protected set

    @Column(name = "client_request_id")
    var clientRequestId: UUID? = null
        protected set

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

    @Column(name = "deleted_at")
    var deletedAt: Instant? = null
        protected set

    constructor(
        reviewId: UUID,
        authorEmployerUserId: UUID,
        body: String,
        visibility: NoteVisibility = NoteVisibility.TEAM_INTERNAL,
        clientRequestId: UUID? = null,
    ) : this() {
        this.id = UUID.randomUUID()
        this.reviewId = reviewId
        this.authorEmployerUserId = authorEmployerUserId
        this.updatedByEmployerUserId = authorEmployerUserId
        this.body = body.trim()
        this.visibility = visibility
        this.clientRequestId = clientRequestId
    }

    fun edit(newBody: String, editedByEmployerUserId: UUID) {
        this.body = newBody.trim()
        this.updatedByEmployerUserId = editedByEmployerUserId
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
    }

    @PreUpdate
    fun onUpdate() {
        updatedAt = Instant.now()
    }
}
