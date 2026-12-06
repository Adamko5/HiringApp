package com.hiringapp.auth.security

import com.hiringapp.shared.auth.AuthenticatedUserPrincipal
import org.springframework.security.core.GrantedAuthority
import org.springframework.security.core.userdetails.UserDetails

class AuthenticatedUserDetails(
    val principal: AuthenticatedUserPrincipal,
    private val passwordHash: String,
) : UserDetails {
    override fun getAuthorities(): Collection<GrantedAuthority> = principal.authorities()

    override fun getPassword(): String = passwordHash

    override fun getUsername(): String = principal.email

    override fun isAccountNonExpired(): Boolean = true

    override fun isAccountNonLocked(): Boolean = true

    override fun isCredentialsNonExpired(): Boolean = true

    override fun isEnabled(): Boolean = principal.status.isLoginAllowed
}
