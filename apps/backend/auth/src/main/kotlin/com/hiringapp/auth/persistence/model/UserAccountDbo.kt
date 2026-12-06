package com.hiringapp.auth.persistence.model

import com.hiringapp.shared.auth.RoleCode
import com.hiringapp.shared.auth.UserAccountStatus
import jakarta.persistence.CascadeType
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.FetchType
import jakarta.persistence.Id
import jakarta.persistence.OneToMany
import jakarta.persistence.PrePersist
import jakarta.persistence.PreUpdate
import jakarta.persistence.Table
import java.time.Instant
import java.util.UUID

@Entity
@Table(name = "users")
class UserAccountDbo protected constructor() {
    @Id
    @Column(nullable = false, updatable = false)
    lateinit var id: UUID
        protected set

    @Column(nullable = false, length = 320, unique = true)
    lateinit var email: String
        protected set

    @Column(name = "display_name", nullable = false, length = 150)
    lateinit var displayName: String
        protected set

    @Column(name = "password_hash", nullable = false, length = 255)
    lateinit var passwordHash: String
        protected set

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    lateinit var status: UserAccountStatus
        protected set

    @Column(name = "created_at", nullable = false, updatable = false)
    lateinit var createdAt: Instant
        protected set

    @Column(name = "updated_at", nullable = false)
    lateinit var updatedAt: Instant
        protected set

    @Column(name = "last_login_at")
    var lastLoginAt: Instant? = null
        protected set

    @Column(name = "email_verified_at")
    var emailVerifiedAt: Instant? = null
        protected set

    @OneToMany(mappedBy = "user", fetch = FetchType.LAZY, cascade = [CascadeType.ALL], orphanRemoval = true)
    val userRoles: MutableSet<UserRoleDbo> = linkedSetOf()

    constructor(
        id: UUID,
        email: String,
        displayName: String,
        passwordHash: String,
        status: UserAccountStatus,
    ) : this() {
        this.id = id
        this.email = email
        this.displayName = displayName
        this.passwordHash = passwordHash
        this.status = status
    }

    fun markEmailVerified() {
        emailVerifiedAt = Instant.now()
    }

    fun grantedRoleCodes(): Set<RoleCode> =
        userRoles
            .asSequence()
            .map { userRole -> userRole.role.code }
            .toCollection(linkedSetOf())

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
