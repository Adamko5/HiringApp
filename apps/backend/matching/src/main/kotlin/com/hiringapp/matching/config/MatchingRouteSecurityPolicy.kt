package com.hiringapp.matching.config

import com.hiringapp.shared.auth.RoleCode
import com.hiringapp.shared.security.servlet.RouteAccess
import com.hiringapp.shared.security.servlet.RouteAuthorizationRule
import com.hiringapp.shared.security.servlet.RouteMatcher
import com.hiringapp.shared.security.servlet.RouteMethod
import com.hiringapp.shared.security.servlet.ServletRouteSecurityPolicy

object MatchingRouteSecurityPolicy : ServletRouteSecurityPolicy {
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
                route = RouteMatcher("/api/matching/status", RouteMethod.GET),
                access = RouteAccess.PermitAll,
            ),
            RouteAuthorizationRule(
                route = RouteMatcher("/api/matching/employer/dashboard", RouteMethod.GET),
                access = RouteAccess.HasRole(RoleCode.EMPLOYER.name),
            ),
            RouteAuthorizationRule(
                route = RouteMatcher("/api/matching/employer/jobs/{jobId}/candidates", RouteMethod.GET),
                access = RouteAccess.HasRole(RoleCode.EMPLOYER.name),
            ),
            RouteAuthorizationRule(
                route = RouteMatcher("/api/matching/employer/jobs/{jobId}/candidates/{candidateUserId}", RouteMethod.GET),
                access = RouteAccess.HasRole(RoleCode.EMPLOYER.name),
            ),
            RouteAuthorizationRule(
                route = RouteMatcher("/api/matching/employer/jobs/{jobId}/saved-candidates/{candidateUserId}", RouteMethod.POST),
                access = RouteAccess.HasRole(RoleCode.EMPLOYER.name),
            ),
            RouteAuthorizationRule(
                route = RouteMatcher("/api/matching/employer/jobs/{jobId}/saved-candidates/{candidateUserId}", RouteMethod.DELETE),
                access = RouteAccess.HasRole(RoleCode.EMPLOYER.name),
            ),
            RouteAuthorizationRule(
                route = RouteMatcher("/api/matching/employer/jobs/{jobId}/reviews/{candidateUserId}/notes", RouteMethod.GET),
                access = RouteAccess.HasRole(RoleCode.EMPLOYER.name),
            ),
            RouteAuthorizationRule(
                route = RouteMatcher("/api/matching/employer/jobs/{jobId}/reviews/{candidateUserId}/notes", RouteMethod.POST),
                access = RouteAccess.HasRole(RoleCode.EMPLOYER.name),
            ),
            RouteAuthorizationRule(
                route = RouteMatcher("/api/matching/employer/review-notes/{noteId}", RouteMethod.PATCH),
                access = RouteAccess.HasRole(RoleCode.EMPLOYER.name),
            ),
            RouteAuthorizationRule(
                route = RouteMatcher("/api/matching/employer/review-notes/{noteId}", RouteMethod.DELETE),
                access = RouteAccess.HasRole(RoleCode.EMPLOYER.name),
            ),
            RouteAuthorizationRule(
                route = RouteMatcher("/api/matching/employer/jobs/{jobId}/reviews", RouteMethod.GET),
                access = RouteAccess.HasRole(RoleCode.EMPLOYER.name),
            ),
            RouteAuthorizationRule(
                route = RouteMatcher("/api/matching/employer/jobs/{jobId}/reviews/{candidateUserId}", RouteMethod.GET),
                access = RouteAccess.HasRole(RoleCode.EMPLOYER.name),
            ),
            RouteAuthorizationRule(
                route = RouteMatcher("/api/matching/employer/jobs/{jobId}/reviews/{candidateUserId}/start", RouteMethod.POST),
                access = RouteAccess.HasRole(RoleCode.EMPLOYER.name),
            ),
            RouteAuthorizationRule(
                route = RouteMatcher("/api/matching/employer/jobs/{jobId}/reviews/{candidateUserId}/status", RouteMethod.PATCH),
                access = RouteAccess.HasRole(RoleCode.EMPLOYER.name),
            ),
            RouteAuthorizationRule(
                route = RouteMatcher("/api/matching/employer/jobs/{jobId}/reviews/{candidateUserId}/invitations", RouteMethod.GET),
                access = RouteAccess.HasRole(RoleCode.EMPLOYER.name),
            ),
            RouteAuthorizationRule(
                route = RouteMatcher("/api/matching/employer/jobs/{jobId}/reviews/{candidateUserId}/invitations", RouteMethod.POST),
                access = RouteAccess.HasRole(RoleCode.EMPLOYER.name),
            ),
            RouteAuthorizationRule(
                route = RouteMatcher("/api/matching/employer/review-invitations/{invitationId}/cancel", RouteMethod.POST),
                access = RouteAccess.HasRole(RoleCode.EMPLOYER.name),
            ),
            RouteAuthorizationRule(
                route = RouteMatcher("/api/matching/employer/jobs/{jobId}/reviews/{candidateUserId}/assign", RouteMethod.PATCH),
                access = RouteAccess.HasRole(RoleCode.EMPLOYER.name),
            ),
            RouteAuthorizationRule(
                route = RouteMatcher("/api/matching/employer/jobs/{jobId}/reviews/{candidateUserId}/activity", RouteMethod.GET),
                access = RouteAccess.HasRole(RoleCode.EMPLOYER.name),
            ),
        )

    override val csrfIgnoredRoutes: List<RouteMatcher> =
        listOf(
            RouteMatcher("/api/matching/employer/jobs/{jobId}/saved-candidates/{candidateUserId}", RouteMethod.POST),
            RouteMatcher("/api/matching/employer/jobs/{jobId}/saved-candidates/{candidateUserId}", RouteMethod.DELETE),
            RouteMatcher("/api/matching/employer/jobs/{jobId}/reviews/{candidateUserId}/notes", RouteMethod.POST),
            RouteMatcher("/api/matching/employer/review-notes/{noteId}", RouteMethod.PATCH),
            RouteMatcher("/api/matching/employer/review-notes/{noteId}", RouteMethod.DELETE),
            RouteMatcher("/api/matching/employer/jobs/{jobId}/reviews/{candidateUserId}/start", RouteMethod.POST),
            RouteMatcher("/api/matching/employer/jobs/{jobId}/reviews/{candidateUserId}/status", RouteMethod.PATCH),
            RouteMatcher("/api/matching/employer/jobs/{jobId}/reviews/{candidateUserId}/invitations", RouteMethod.POST),
            RouteMatcher("/api/matching/employer/review-invitations/{invitationId}/cancel", RouteMethod.POST),
            RouteMatcher("/api/matching/employer/jobs/{jobId}/reviews/{candidateUserId}/assign", RouteMethod.PATCH),
        )
}