package com.hiringapp.auth.persistence.model

import com.hiringapp.shared.auth.RoleCode
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.FetchType
import jakarta.persistence.Id
import jakarta.persistence.OneToMany
import jakarta.persistence.PrePersist
import jakarta.persistence.Table
import java.time.Instant

@Entity
@Table(name = "roles")
class RoleDbo protected constructor() {
    @Id
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50, updatable = false)
    lateinit var code: RoleCode
        protected set

    @Column(name = "display_name", nullable = false, length = 100)
    lateinit var displayName: String
        protected set

    @Column(length = 255)
    var description: String? = null
        protected set

    @Column(name = "created_at", nullable = false, updatable = false)
    lateinit var createdAt: Instant
        protected set

    @OneToMany(mappedBy = "role", fetch = FetchType.LAZY)
    val userRoles: MutableSet<UserRoleDbo> = linkedSetOf()

    constructor(
        code: RoleCode,
        displayName: String,
        description: String? = null,
    ) : this() {
        this.code = code
        this.displayName = displayName
        this.description = description
    }

    @PrePersist
    fun onCreate() {
        if (!::createdAt.isInitialized) {
            createdAt = Instant.now()
        }
    }
}
