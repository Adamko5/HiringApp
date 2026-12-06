package com.hiringapp.email.config

import com.hiringapp.shared.security.servlet.RouteAccess
import com.hiringapp.shared.security.servlet.RouteAuthorizationRule
import com.hiringapp.shared.security.servlet.RouteMatcher
import com.hiringapp.shared.security.servlet.RouteMethod
import com.hiringapp.shared.security.servlet.ServletRouteSecurityPolicy
import org.springframework.stereotype.Component

@Component
object EmailRouteSecurityPolicy : ServletRouteSecurityPolicy {
    override val authorizationRules: List<RouteAuthorizationRule> = listOf(
        RouteAuthorizationRule(
            route = RouteMatcher("/api/email/unsubscribe/**", RouteMethod.GET),
            access = RouteAccess.PermitAll,
        ),
        RouteAuthorizationRule(
            route = RouteMatcher("/api/email/unsubscribe/**", RouteMethod.POST),
            access = RouteAccess.PermitAll,
        ),
        RouteAuthorizationRule(
            route = RouteMatcher("/actuator/health/**"),
            access = RouteAccess.PermitAll,
        ),
        RouteAuthorizationRule(
            route = RouteMatcher("/api/internal/email/**"),
            access = RouteAccess.Authenticated,
        ),
    )

    override val csrfIgnoredRoutes: List<RouteMatcher> =
        listOf(
            RouteMatcher("/api/internal/email/**", RouteMethod.POST),
        )
}
