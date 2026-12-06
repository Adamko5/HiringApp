package com.hiringapp.shared.security.servlet

data class RouteMatcher(
    val pattern: String,
    val method: RouteMethod? = null,
)

data class RouteAuthorizationRule(
    val route: RouteMatcher,
    val access: RouteAccess,
)

enum class RouteMethod {
    DELETE,
    GET,
    HEAD,
    OPTIONS,
    PATCH,
    POST,
    PUT,
}

sealed interface RouteAccess {
    data object Authenticated : RouteAccess

    data object DenyAll : RouteAccess

    data class HasAnyRole(
        val roles: Set<String>,
    ) : RouteAccess

    data class HasRole(
        val role: String,
    ) : RouteAccess

    data object PermitAll : RouteAccess
}

interface ServletRouteSecurityPolicy {
    val authorizationRules: List<RouteAuthorizationRule>

    val csrfIgnoredRoutes: List<RouteMatcher>
        get() = emptyList()

    val logoutUrl: String?
        get() = null
}
