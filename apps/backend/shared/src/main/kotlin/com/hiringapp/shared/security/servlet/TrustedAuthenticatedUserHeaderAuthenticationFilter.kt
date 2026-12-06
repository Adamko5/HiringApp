package com.hiringapp.shared.security.servlet

import com.hiringapp.shared.auth.AuthenticatedUserHeaders
import com.hiringapp.shared.auth.AuthenticatedUserPrincipal
import com.hiringapp.shared.auth.RoleCode
import com.hiringapp.shared.auth.UserAccountStatus
import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource
import org.springframework.web.filter.OncePerRequestFilter
import java.util.UUID

class TrustedAuthenticatedUserHeaderAuthenticationFilter : OncePerRequestFilter() {
    override fun doFilterInternal(
        request: HttpServletRequest,
        response: HttpServletResponse,
        filterChain: FilterChain,
    ) {
        val currentAuthentication = SecurityContextHolder.getContext().authentication
        if (currentAuthentication?.isAuthenticated == true && currentAuthentication.principal is AuthenticatedUserPrincipal) {
            filterChain.doFilter(request, response)
            return
        }

        request.toAuthenticatedUserPrincipal()?.let { principal ->
            val authentication =
                UsernamePasswordAuthenticationToken.authenticated(
                    principal,
                    null,
                    principal.authorities(),
                ).apply {
                    details = WebAuthenticationDetailsSource().buildDetails(request)
                }

            SecurityContextHolder.getContext().authentication = authentication
        }

        filterChain.doFilter(request, response)
    }
}

private fun HttpServletRequest.toAuthenticatedUserPrincipal(): AuthenticatedUserPrincipal? {
    val userId = getHeaderValue(AuthenticatedUserHeaders.USER_ID) ?: return null
    val email = getHeaderValue(AuthenticatedUserHeaders.EMAIL) ?: return null
    val displayName = getHeaderValue(AuthenticatedUserHeaders.DISPLAY_NAME) ?: return null
    val rolesHeader = getHeaderValue(AuthenticatedUserHeaders.ROLES) ?: return null
    val statusHeader = getHeaderValue(AuthenticatedUserHeaders.STATUS) ?: return null

    return runCatching {
        AuthenticatedUserPrincipal(
            userId = UUID.fromString(userId),
            email = email,
            displayName = displayName,
            roles = rolesHeader.toRoleCodes(),
            status = UserAccountStatus.valueOf(statusHeader),
        )
    }.getOrNull()
}

private fun HttpServletRequest.getHeaderValue(name: String): String? = getHeader(name)?.trim()?.takeIf(String::isNotEmpty)

private fun String.toRoleCodes(): Set<RoleCode> =
    split(AuthenticatedUserHeaders.ROLES_SEPARATOR)
        .asSequence()
        .map(String::trim)
        .filter(String::isNotEmpty)
        .map(RoleCode::valueOf)
        .toSet()
