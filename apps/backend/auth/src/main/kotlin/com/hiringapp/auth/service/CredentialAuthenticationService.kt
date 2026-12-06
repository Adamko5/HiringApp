package com.hiringapp.auth.service

import com.hiringapp.auth.exception.AccountDisabledException
import com.hiringapp.auth.exception.InvalidCredentialsException
import com.hiringapp.auth.security.AuthenticatedUserDetails
import com.hiringapp.shared.auth.AuthenticatedUserPrincipal
import org.springframework.security.authentication.AuthenticationManager
import org.springframework.security.authentication.DisabledException
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.AuthenticationException
import org.springframework.stereotype.Service
import java.util.Locale

@Service
class CredentialAuthenticationService(
    private val authenticationManager: AuthenticationManager,
) {
    fun authenticate(
        email: String,
        password: String,
    ): AuthenticatedUserPrincipal {
        val normalizedEmail = email.trim().lowercase(Locale.ROOT)
        val authentication =
            try {
                authenticationManager.authenticate(
                    UsernamePasswordAuthenticationToken.unauthenticated(normalizedEmail, password),
                )
            } catch (_: DisabledException) {
                throw AccountDisabledException()
            } catch (_: AuthenticationException) {
                throw InvalidCredentialsException()
            }

        return when (val principal = authentication.principal) {
            is AuthenticatedUserDetails -> {
                principal.principal
            }

            is AuthenticatedUserPrincipal -> {
                principal
            }

            else -> {
                error(
                    "Unexpected authenticated principal type: ${principal?.let { value -> value::class.qualifiedName } ?: "null"}",
                )
            }
        }
    }
}
