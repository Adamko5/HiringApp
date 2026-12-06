package com.hiringapp.auth.config

import com.hiringapp.shared.security.servlet.RouteAccess
import com.hiringapp.shared.security.servlet.RouteAuthorizationRule
import com.hiringapp.shared.security.servlet.RouteMatcher
import com.hiringapp.shared.security.servlet.RouteMethod
import com.hiringapp.shared.security.servlet.ServletRouteSecurityPolicy

object AuthRouteSecurityPolicy : ServletRouteSecurityPolicy {
    override val authorizationRules: List<RouteAuthorizationRule> =
        listOf(
            RouteAuthorizationRule(
                route = RouteMatcher("/v3/api-docs", RouteMethod.GET),
                access = RouteAccess.PermitAll,
            ),
            RouteAuthorizationRule(
                route = RouteMatcher("/v3/api-docs.yaml", RouteMethod.GET),
                access = RouteAccess.PermitAll,
            ),
            RouteAuthorizationRule(
                route = RouteMatcher("/v3/api-docs/**", RouteMethod.GET),
                access = RouteAccess.PermitAll,
            ),
            RouteAuthorizationRule(
                route = RouteMatcher("/api/auth/login", RouteMethod.POST),
                access = RouteAccess.PermitAll,
            ),
            RouteAuthorizationRule(
                route = RouteMatcher("/api/auth/register", RouteMethod.POST),
                access = RouteAccess.PermitAll,
            ),
            RouteAuthorizationRule(
                route = RouteMatcher("/api/auth/logout", RouteMethod.POST),
                access = RouteAccess.Authenticated,
            ),
            RouteAuthorizationRule(
                route = RouteMatcher("/api/auth/me", RouteMethod.GET),
                access = RouteAccess.Authenticated,
            ),
        )

    override val csrfIgnoredRoutes: List<RouteMatcher> =
        listOf(
            RouteMatcher("/api/auth/login", RouteMethod.POST),
            RouteMatcher("/api/auth/register", RouteMethod.POST),
            RouteMatcher("/api/auth/logout", RouteMethod.POST),
        )

    override val logoutUrl: String = "/api/auth/logout"
}
