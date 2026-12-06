package com.hiringapp.auth.persistence.model

import jakarta.persistence.Column
import jakarta.persistence.EmbeddedId
import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.MapsId
import jakarta.persistence.PrePersist
import jakarta.persistence.Table
import java.time.Instant

@Entity
@Table(name = "user_roles")
class UserRoleDbo protected constructor() {
    @EmbeddedId
    var id: UserRoleId = UserRoleId()
        protected set

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId("userId")
    @JoinColumn(name = "user_id", nullable = false)
    lateinit var user: UserAccountDbo
        protected set

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId("roleCode")
    @JoinColumn(name = "role_code", nullable = false)
    lateinit var role: RoleDbo
        protected set

    @Column(name = "granted_at", nullable = false, updatable = false)
    lateinit var grantedAt: Instant
        protected set

    constructor(
        user: UserAccountDbo,
        role: RoleDbo,
    ) : this() {
        this.user = user
        this.role = role
        this.id =
            UserRoleId(
                userId = user.id,
                roleCode = role.code,
            )
    }

    @PrePersist
    fun onCreate() {
        if (id.userId == null || id.roleCode == null) {
            id =
                UserRoleId(
                    userId = user.id,
                    roleCode = role.code,
                )
        }

        if (!::grantedAt.isInitialized) {
            grantedAt = Instant.now()
        }
    }
}
