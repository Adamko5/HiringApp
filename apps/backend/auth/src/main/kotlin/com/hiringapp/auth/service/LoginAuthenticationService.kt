package com.hiringapp.auth.service

import com.hiringapp.shared.auth.AuthenticatedUserPrincipal
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.security.web.authentication.session.SessionAuthenticationStrategy
import org.springframework.security.web.context.SecurityContextRepository
import org.springframework.stereotype.Service

@Service
class LoginAuthenticationService(
    private val credentialAuthenticationService: CredentialAuthenticationService,
    private val securityContextRepository: SecurityContextRepository,
    private val sessionAuthenticationStrategy: SessionAuthenticationStrategy,
) {
    fun login(
        email: String,
        password: String,
        httpRequest: HttpServletRequest,
        httpResponse: HttpServletResponse,
    ): AuthenticatedUserPrincipal {
        val principal = credentialAuthenticationService.authenticate(email = email, password = password)
        val authentication =
            UsernamePasswordAuthenticationToken.authenticated(
                principal,
                null,
                principal.authorities(),
            )

        sessionAuthenticationStrategy.onAuthentication(authentication, httpRequest, httpResponse)

        val securityContext =
            SecurityContextHolder.createEmptyContext().apply {
                this.authentication = authentication
            }
        SecurityContextHolder.setContext(securityContext)
        securityContextRepository.saveContext(securityContext, httpRequest, httpResponse)

        return principal
    }
}
