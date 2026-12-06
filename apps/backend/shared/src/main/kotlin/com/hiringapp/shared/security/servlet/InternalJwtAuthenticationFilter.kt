package com.hiringapp.shared.security.servlet

import com.hiringapp.shared.auth.internal.InternalTokenHeaders
import com.hiringapp.shared.auth.internal.InternalTokenService
import com.hiringapp.shared.auth.internal.toAuthenticatedUserPrincipal
import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.slf4j.LoggerFactory
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource
import org.springframework.web.filter.OncePerRequestFilter

/**
 * Reads the [InternalTokenHeaders.INTERNAL_TOKEN] header set by the gateway,
 * validates it using [InternalTokenService], and populates the Spring Security
 * authentication context with the parsed principal.
 *
 * This filter is used in downstream services (candidate, employer, matching)
 * that are called behind the gateway.  It replaces the older
 * [TrustedAuthenticatedUserHeaderAuthenticationFilter] which relied on five
 * separate plain-text headers.
 */
class InternalJwtAuthenticationFilter(
    private val tokenService: InternalTokenService,
) : OncePerRequestFilter() {
    private val log = LoggerFactory.getLogger(javaClass)

    override fun doFilterInternal(
        request: HttpServletRequest,
        response: HttpServletResponse,
        filterChain: FilterChain,
    ) {
        val currentAuthentication = SecurityContextHolder.getContext().authentication
        if (currentAuthentication?.isAuthenticated == true && currentAuthentication.principal is com.hiringapp.shared.auth.AuthenticatedUserPrincipal) {
            filterChain.doFilter(request, response)
            return
        }

        val tokenHeader = request.getHeader(InternalTokenHeaders.INTERNAL_TOKEN)
        if (tokenHeader.isNullOrBlank()) {
            log.debug("No internal token header on {} {}", request.method, request.requestURI)
            filterChain.doFilter(request, response)
            return
        }

        log.debug("Internal token header present (first 50 chars={}) on {} {}", tokenHeader.take(50), request.method, request.requestURI)

        val validated = tokenService.validateToken(tokenHeader)
        if (validated != null) {
            log.info("Internal token validated successfully for userId={}", validated.userId)
            val principal = validated.toAuthenticatedUserPrincipal()
            val authentication =
                UsernamePasswordAuthenticationToken.authenticated(
                    principal,
                    null,
                    principal.authorities(),
                ).apply {
                    details = WebAuthenticationDetailsSource().buildDetails(request)
                }

            SecurityContextHolder.getContext().authentication = authentication
        } else {
            log.warn("Internal token validation FAILED on {} {}", request.method, request.requestURI)
        }

        filterChain.doFilter(request, response)
    }
}
