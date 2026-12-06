package com.hiringapp.storage.config

import com.hiringapp.shared.security.servlet.RouteAccess
import com.hiringapp.shared.security.servlet.RouteAuthorizationRule
import com.hiringapp.shared.security.servlet.RouteMatcher
import com.hiringapp.shared.security.servlet.RouteMethod
import com.hiringapp.shared.security.servlet.ServletRouteSecurityPolicy

object StorageRouteSecurityPolicy : ServletRouteSecurityPolicy {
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
                route = RouteMatcher("/api/storage/status", RouteMethod.GET),
                access = RouteAccess.PermitAll,
            ),
            RouteAuthorizationRule(
                route = RouteMatcher("/api/storage/upload", RouteMethod.POST),
                access = RouteAccess.Authenticated,
            ),
            RouteAuthorizationRule(
                route = RouteMatcher("/api/storage/files/{id}", RouteMethod.GET),
                access = RouteAccess.Authenticated,
            ),
            RouteAuthorizationRule(
                route = RouteMatcher("/api/storage/files/{id}/download", RouteMethod.GET),
                access = RouteAccess.Authenticated,
            ),
        )

    override val csrfIgnoredRoutes: List<RouteMatcher> =
        listOf(
            RouteMatcher("/api/storage/upload", RouteMethod.POST),
        )
}
