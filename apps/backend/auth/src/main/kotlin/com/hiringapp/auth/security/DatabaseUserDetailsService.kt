package com.hiringapp.auth.security

import com.hiringapp.auth.persistence.repository.UserAccountRepository
import com.hiringapp.shared.auth.AuthenticatedUserPrincipal
import org.springframework.context.annotation.Profile
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.security.core.userdetails.UserDetailsService
import org.springframework.security.core.userdetails.UsernameNotFoundException
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.Locale

@Service
@Profile("!openapi")
class DatabaseUserDetailsService(
    private val userAccountRepository: UserAccountRepository,
) : UserDetailsService {
    @Transactional(readOnly = true)
    override fun loadUserByUsername(username: String): UserDetails {
        val normalizedEmail = username.trim().lowercase(Locale.ROOT)
        val userAccount =
            userAccountRepository.findByEmail(normalizedEmail)
                ?: throw UsernameNotFoundException("Invalid credentials")

        val principal =
            AuthenticatedUserPrincipal(
                userId = userAccount.id,
                email = userAccount.email,
                displayName = userAccount.displayName,
                roles = userAccount.grantedRoleCodes(),
                status = userAccount.status,
            )

        return AuthenticatedUserDetails(
            principal = principal,
            passwordHash = userAccount.passwordHash,
        )
    }
}
