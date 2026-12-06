package com.hiringapp.employer.persistence.model.job

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.PrePersist
import jakarta.persistence.Table
import java.time.Instant
import java.util.UUID

@Entity
@Table(name = "company_invites")
class InviteDbo protected constructor() {
    @Id
    @Column(nullable = false, updatable = false)
    lateinit var id: UUID
        protected set

    @Column(name = "company_id", nullable = false)
    lateinit var companyId: UUID
        protected set

    @Column(name = "invited_email", nullable = false, length = 320)
    lateinit var invitedEmail: String
        protected set

    @Column(name = "invite_token", nullable = false, length = 64, unique = true)
    lateinit var inviteToken: String
        protected set

    @Column(nullable = false, length = 20)
    lateinit var status: String
        protected set

    @Column(name = "invited_by_user_id", nullable = false)
    lateinit var invitedByUserId: UUID
        protected set

    @Column(name = "accepted_by_user_id")
    var acceptedByUserId: UUID? = null
        protected set

    @Column(name = "expires_at", nullable = false)
    lateinit var expiresAt: Instant
        protected set

    @Column(name = "created_at", nullable = false, updatable = false)
    lateinit var createdAt: Instant
        protected set

    @Column(name = "accepted_at")
    var acceptedAt: Instant? = null
        protected set

    constructor(
        id: UUID,
        companyId: UUID,
        invitedEmail: String,
        inviteToken: String,
        invitedByUserId: UUID,
        expiresAt: Instant,
    ) : this() {
        this.id = id
        this.companyId = companyId
        this.invitedEmail = invitedEmail
        this.inviteToken = inviteToken
        this.invitedByUserId = invitedByUserId
        this.expiresAt = expiresAt
        this.status = "PENDING"
    }

    fun accept(acceptedByUserId: UUID) {
        this.status = "ACCEPTED"
        this.acceptedByUserId = acceptedByUserId
        this.acceptedAt = Instant.now()
    }

    fun cancel() {
        this.status = "CANCELLED"
    }

    fun expire() {
        if (status == "PENDING") {
            this.status = "EXPIRED"
        }
    }

    val isExpired: Boolean
        get() = status == "EXPIRED" || Instant.now().isAfter(expiresAt)

    @PrePersist
    fun onCreate() {
        if (!::createdAt.isInitialized) {
            createdAt = Instant.now()
        }
    }
}
