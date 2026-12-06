package com.hiringapp.shared.auth

import org.springframework.security.core.AuthenticatedPrincipal
import org.springframework.security.core.GrantedAuthority
import org.springframework.security.core.authority.SimpleGrantedAuthority
import java.io.Serializable
import java.util.UUID

data class AuthenticatedUserPrincipal(
    val userId: UUID,
    val email: String,
    val displayName: String,
    val roles: Set<RoleCode>,
    val status: UserAccountStatus,
) : AuthenticatedPrincipal,
    Serializable {
    override fun getName(): String = email

    fun authorities(): Set<GrantedAuthority> =
        roles
            .asSequence()
            .sortedBy(RoleCode::name)
            .map { role -> SimpleGrantedAuthority(role.authority) }
            .toSet()

    fun hasRole(role: RoleCode): Boolean = roles.contains(role)

    val isAdministrator: Boolean
        get() = hasRole(RoleCode.ADMINISTRATOR)

    companion object {
        private const val serialVersionUID: Long = 1L
    }
}
