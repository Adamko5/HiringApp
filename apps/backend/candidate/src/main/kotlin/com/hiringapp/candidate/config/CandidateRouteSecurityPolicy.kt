package com.hiringapp.candidate.config

import com.hiringapp.shared.auth.RoleCode
import com.hiringapp.shared.security.servlet.RouteAccess
import com.hiringapp.shared.security.servlet.RouteAuthorizationRule
import com.hiringapp.shared.security.servlet.RouteMatcher
import com.hiringapp.shared.security.servlet.RouteMethod
import com.hiringapp.shared.security.servlet.ServletRouteSecurityPolicy

object CandidateRouteSecurityPolicy : ServletRouteSecurityPolicy {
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
                route = RouteMatcher("/api/candidate/status", RouteMethod.GET),
                access = RouteAccess.PermitAll,
            ),
            RouteAuthorizationRule(
                route = RouteMatcher("/api/candidate/skills", RouteMethod.GET),
                access = RouteAccess.Authenticated,
            ),
            RouteAuthorizationRule(
                route = RouteMatcher("/api/candidate/me", RouteMethod.GET),
                access = RouteAccess.HasRole(RoleCode.CANDIDATE.name),
            ),
            RouteAuthorizationRule(
                route = RouteMatcher("/api/candidate/me", RouteMethod.PUT),
                access = RouteAccess.HasRole(RoleCode.CANDIDATE.name),
            ),
            RouteAuthorizationRule(
                route = RouteMatcher("/api/candidate/me", RouteMethod.DELETE),
                access = RouteAccess.HasRole(RoleCode.CANDIDATE.name),
            ),
            RouteAuthorizationRule(
                route = RouteMatcher("/api/internal/candidate/profile", RouteMethod.POST),
                access = RouteAccess.Authenticated,
            ),
            RouteAuthorizationRule(
                route = RouteMatcher("/api/internal/candidate/discovery/profiles", RouteMethod.GET),
                access = RouteAccess.HasAnyRole(setOf(RoleCode.EMPLOYER.name, RoleCode.ADMINISTRATOR.name)),
            ),
            RouteAuthorizationRule(
                route = RouteMatcher("/api/internal/candidate/discovery/profiles/count", RouteMethod.GET),
                access = RouteAccess.HasAnyRole(setOf(RoleCode.EMPLOYER.name, RoleCode.ADMINISTRATOR.name)),
            ),
            RouteAuthorizationRule(
                route = RouteMatcher("/api/internal/candidate/discovery/profiles/{candidateUserId}", RouteMethod.GET),
                access = RouteAccess.HasAnyRole(setOf(RoleCode.EMPLOYER.name, RoleCode.ADMINISTRATOR.name)),
            ),
        )

    override val csrfIgnoredRoutes: List<RouteMatcher> =
        listOf(
            RouteMatcher("/api/candidate/me", RouteMethod.PUT),
            RouteMatcher("/api/candidate/me", RouteMethod.DELETE),
            RouteMatcher("/api/internal/candidate/profile", RouteMethod.POST),
        )
}
