package com.hiringapp.auth.persistence.model

import com.hiringapp.shared.auth.RoleCode
import jakarta.persistence.Column
import jakarta.persistence.Embeddable
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import java.io.Serializable
import java.util.UUID

@Embeddable
data class UserRoleId(
    @Column(name = "user_id", nullable = false)
    var userId: UUID? = null,
    @Enumerated(EnumType.STRING)
    @Column(name = "role_code", nullable = false, length = 50)
    var roleCode: RoleCode? = null,
) : Serializable {
    companion object {
        private const val serialVersionUID: Long = 1L
    }
}
