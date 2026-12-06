package com.hiringapp.employer.config

import com.hiringapp.shared.auth.RoleCode
import com.hiringapp.shared.security.servlet.RouteAccess
import com.hiringapp.shared.security.servlet.RouteAuthorizationRule
import com.hiringapp.shared.security.servlet.RouteMatcher
import com.hiringapp.shared.security.servlet.RouteMethod
import com.hiringapp.shared.security.servlet.ServletRouteSecurityPolicy

object EmployerRouteSecurityPolicy : ServletRouteSecurityPolicy {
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
                route = RouteMatcher("/api/employer/status", RouteMethod.GET),
                access = RouteAccess.PermitAll,
            ),
            RouteAuthorizationRule(
                route = RouteMatcher("/api/employer/me", RouteMethod.GET),
                access = RouteAccess.HasRole(RoleCode.EMPLOYER.name),
            ),
            RouteAuthorizationRule(
                route = RouteMatcher("/api/employer/me", RouteMethod.PUT),
                access = RouteAccess.HasRole(RoleCode.EMPLOYER.name),
            ),
            RouteAuthorizationRule(
                route = RouteMatcher("/api/employer/me", RouteMethod.DELETE),
                access = RouteAccess.HasRole(RoleCode.EMPLOYER.name),
            ),
            // Job workspace endpoints
            RouteAuthorizationRule(
                route = RouteMatcher("/api/employer/job-workspace", RouteMethod.GET),
                access = RouteAccess.HasRole(RoleCode.EMPLOYER.name),
            ),
            RouteAuthorizationRule(
                route = RouteMatcher("/api/employer/jobs", RouteMethod.GET),
                access = RouteAccess.HasRole(RoleCode.EMPLOYER.name),
            ),
            RouteAuthorizationRule(
                route = RouteMatcher("/api/employer/jobs", RouteMethod.POST),
                access = RouteAccess.HasRole(RoleCode.EMPLOYER.name),
            ),
            RouteAuthorizationRule(
                route = RouteMatcher("/api/employer/jobs/{jobId}", RouteMethod.GET),
                access = RouteAccess.HasRole(RoleCode.EMPLOYER.name),
            ),
            RouteAuthorizationRule(
                route = RouteMatcher("/api/employer/jobs/{jobId}", RouteMethod.PUT),
                access = RouteAccess.HasRole(RoleCode.EMPLOYER.name),
            ),
            RouteAuthorizationRule(
                route = RouteMatcher("/api/employer/jobs/{jobId}/publish", RouteMethod.POST),
                access = RouteAccess.HasRole(RoleCode.EMPLOYER.name),
            ),
            RouteAuthorizationRule(
                route = RouteMatcher("/api/employer/jobs/{jobId}/close", RouteMethod.POST),
                access = RouteAccess.HasRole(RoleCode.EMPLOYER.name),
            ),
            RouteAuthorizationRule(
                route = RouteMatcher("/api/employer/jobs/{jobId}/archive", RouteMethod.POST),
                access = RouteAccess.HasRole(RoleCode.EMPLOYER.name),
            ),
            RouteAuthorizationRule(
                route = RouteMatcher("/api/employer/skills", RouteMethod.GET),
                access = RouteAccess.HasRole(RoleCode.EMPLOYER.name),
            ),
            RouteAuthorizationRule(
                route = RouteMatcher("/api/employer/companies", RouteMethod.POST),
                access = RouteAccess.HasRole(RoleCode.EMPLOYER.name),
            ),
            RouteAuthorizationRule(
                route = RouteMatcher("/api/employer/companies/current", RouteMethod.GET),
                access = RouteAccess.HasRole(RoleCode.EMPLOYER.name),
            ),
            RouteAuthorizationRule(
                route = RouteMatcher("/api/employer/companies/current", RouteMethod.PUT),
                access = RouteAccess.HasRole(RoleCode.EMPLOYER.name),
            ),
            RouteAuthorizationRule(
                route = RouteMatcher("/api/employer/companies/{companyId}/invites", RouteMethod.GET),
                access = RouteAccess.HasRole(RoleCode.EMPLOYER.name),
            ),
            RouteAuthorizationRule(
                route = RouteMatcher("/api/employer/companies/{companyId}/invites", RouteMethod.POST),
                access = RouteAccess.HasRole(RoleCode.EMPLOYER.name),
            ),
            RouteAuthorizationRule(
                route = RouteMatcher("/api/employer/companies/{companyId}/invites/{inviteId}", RouteMethod.DELETE),
                access = RouteAccess.HasRole(RoleCode.EMPLOYER.name),
            ),
            RouteAuthorizationRule(
                route = RouteMatcher("/api/employer/invites/accept", RouteMethod.POST),
                access = RouteAccess.HasRole(RoleCode.EMPLOYER.name),
            ),
            // Internal endpoints
            RouteAuthorizationRule(
                route = RouteMatcher("/api/internal/employer/profile", RouteMethod.POST),
                access = RouteAccess.Authenticated,
            ),
            RouteAuthorizationRule(
                route = RouteMatcher("/api/internal/employer/context/me", RouteMethod.GET),
                access = RouteAccess.HasAnyRole(setOf(RoleCode.EMPLOYER.name, RoleCode.ADMINISTRATOR.name)),
            ),
            RouteAuthorizationRule(
                route = RouteMatcher("/api/internal/employer/jobs/{jobId}/matching-context", RouteMethod.GET),
                access = RouteAccess.HasAnyRole(setOf(RoleCode.EMPLOYER.name, RoleCode.ADMINISTRATOR.name)),
            ),
        )

    override val csrfIgnoredRoutes: List<RouteMatcher> =
        listOf(
            RouteMatcher("/api/employer/me", RouteMethod.PUT),
            RouteMatcher("/api/employer/me", RouteMethod.DELETE),
            RouteMatcher("/api/employer/jobs", RouteMethod.POST),
            RouteMatcher("/api/employer/jobs/{jobId}", RouteMethod.PUT),
            RouteMatcher("/api/employer/jobs/{jobId}/publish", RouteMethod.POST),
            RouteMatcher("/api/employer/jobs/{jobId}/close", RouteMethod.POST),
            RouteMatcher("/api/employer/jobs/{jobId}/archive", RouteMethod.POST),
            RouteMatcher("/api/employer/companies", RouteMethod.POST),
            RouteMatcher("/api/employer/companies/current", RouteMethod.PUT),
            RouteMatcher("/api/employer/companies/{companyId}/invites", RouteMethod.POST),
            RouteMatcher("/api/employer/companies/{companyId}/invites/{inviteId}", RouteMethod.DELETE),
            RouteMatcher("/api/employer/invites/accept", RouteMethod.POST),
            RouteMatcher("/api/internal/employer/profile", RouteMethod.POST),
        )
}
