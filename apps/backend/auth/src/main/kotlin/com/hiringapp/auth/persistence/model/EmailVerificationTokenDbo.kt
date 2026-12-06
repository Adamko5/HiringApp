package com.hiringapp.auth.persistence.model

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.Instant
import java.util.UUID

@Entity
@Table(name = "email_verification_token")
class EmailVerificationTokenDbo protected constructor() {
    @Id
    @Column(nullable = false, updatable = false)
    lateinit var id: UUID
        protected set

    @Column(name = "user_id", nullable = false, updatable = false)
    lateinit var userId: UUID
        protected set

    @Column(name = "token_hash", nullable = false, length = 128, unique = true)
    lateinit var tokenHash: String
        protected set

    @Column(name = "expires_at", nullable = false)
    lateinit var expiresAt: Instant
        protected set

    @Column(name = "verified_at")
    var verifiedAt: Instant? = null
        protected set

    @Column(name = "created_at", nullable = false, updatable = false)
    lateinit var createdAt: Instant
        protected set

    constructor(
        id: UUID,
        userId: UUID,
        tokenHash: String,
        expiresAt: Instant,
    ) : this() {
        this.id = id
        this.userId = userId
        this.tokenHash = tokenHash
        this.expiresAt = expiresAt
        this.createdAt = Instant.now()
    }

    fun markVerified() {
        verifiedAt = Instant.now()
    }
}