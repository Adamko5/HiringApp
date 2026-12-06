package com.hiringapp.notification.config

import com.hiringapp.shared.security.servlet.RouteAccess
import com.hiringapp.shared.security.servlet.RouteAuthorizationRule
import com.hiringapp.shared.security.servlet.RouteMatcher
import com.hiringapp.shared.security.servlet.RouteMethod
import com.hiringapp.shared.security.servlet.ServletRouteSecurityPolicy

object NotificationRouteSecurityPolicy : ServletRouteSecurityPolicy {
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
                route = RouteMatcher("/api/notifications/status", RouteMethod.GET),
                access = RouteAccess.PermitAll,
            ),
            RouteAuthorizationRule(
                route = RouteMatcher("/api/notifications/stream", RouteMethod.GET),
                access = RouteAccess.Authenticated,
            ),
            RouteAuthorizationRule(
                route = RouteMatcher("/api/notifications", RouteMethod.GET),
                access = RouteAccess.Authenticated,
            ),
            RouteAuthorizationRule(
                route = RouteMatcher("/api/notifications/{id}", RouteMethod.GET),
                access = RouteAccess.Authenticated,
            ),
            RouteAuthorizationRule(
                route = RouteMatcher("/api/notifications/unread-count", RouteMethod.GET),
                access = RouteAccess.Authenticated,
            ),
            RouteAuthorizationRule(
                route = RouteMatcher("/api/notifications/{id}/read", RouteMethod.PATCH),
                access = RouteAccess.Authenticated,
            ),
            RouteAuthorizationRule(
                route = RouteMatcher("/api/notifications/read-all", RouteMethod.PATCH),
                access = RouteAccess.Authenticated,
            ),
            RouteAuthorizationRule(
                route = RouteMatcher("/api/notifications/{id}", RouteMethod.DELETE),
                access = RouteAccess.Authenticated,
            ),
            RouteAuthorizationRule(
                route = RouteMatcher("/api/notifications/preferences", RouteMethod.GET),
                access = RouteAccess.Authenticated,
            ),
            RouteAuthorizationRule(
                route = RouteMatcher("/api/notifications/preferences", RouteMethod.PUT),
                access = RouteAccess.Authenticated,
            ),
            RouteAuthorizationRule(
                route = RouteMatcher("/api/internal/notification/notifications", RouteMethod.POST),
                access = RouteAccess.Authenticated,
            ),
            RouteAuthorizationRule(
                route = RouteMatcher("/api/internal/notification/preferences/{userId}/unsubscribe-email", RouteMethod.POST),
                access = RouteAccess.Authenticated,
            ),
        )

    override val csrfIgnoredRoutes: List<RouteMatcher> =
        listOf(
            RouteMatcher("/api/notifications/{id}/read", RouteMethod.PATCH),
            RouteMatcher("/api/notifications/read-all", RouteMethod.PATCH),
            RouteMatcher("/api/notifications/{id}", RouteMethod.DELETE),
            RouteMatcher("/api/notifications/preferences", RouteMethod.PUT),
            RouteMatcher("/api/internal/notification/notifications", RouteMethod.POST),
        )
}
