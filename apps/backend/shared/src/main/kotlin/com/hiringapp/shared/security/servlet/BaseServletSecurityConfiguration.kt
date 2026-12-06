package com.hiringapp.shared.security.servlet

import org.springframework.context.annotation.Bean
import org.springframework.http.HttpMethod
import org.springframework.http.HttpStatus
import org.springframework.security.config.Customizer
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer
import org.springframework.security.config.annotation.web.configurers.AuthorizeHttpRequestsConfigurer
import org.springframework.security.config.http.SessionCreationPolicy
import org.springframework.security.web.SecurityFilterChain
import org.springframework.security.web.authentication.HttpStatusEntryPoint
import org.springframework.security.web.authentication.logout.HttpStatusReturningLogoutSuccessHandler
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher

open class BaseServletSecurityConfiguration(
    private val routeSecurityPolicy: ServletRouteSecurityPolicy,
) {
    protected open fun sessionCreationPolicy(): SessionCreationPolicy = SessionCreationPolicy.IF_REQUIRED

    protected open fun customizeHttp(http: HttpSecurity) = Unit

    @Bean
    fun securityFilterChain(http: HttpSecurity): SecurityFilterChain {
        http
            .csrf { csrf ->
                val ignoredMatchers =
                    routeSecurityPolicy.csrfIgnoredRoutes
                        .map { route -> route.toRequestMatcher() }
                        .toTypedArray()

                if (ignoredMatchers.isNotEmpty()) {
                    csrf.ignoringRequestMatchers(*ignoredMatchers)
                }
            }.cors(Customizer.withDefaults())
            .httpBasic(AbstractHttpConfigurer<*, *>::disable)
            .formLogin(AbstractHttpConfigurer<*, *>::disable)
            .sessionManagement { sessions ->
                sessions.sessionCreationPolicy(sessionCreationPolicy())
            }.exceptionHandling { exceptions ->
                exceptions.authenticationEntryPoint(HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED))
            }.authorizeHttpRequests { authorize ->
                authorize.requestMatchers("/actuator/health", "/actuator/info").permitAll()

                routeSecurityPolicy.authorizationRules
                    .forEach { rule -> authorize.applyRouteRule(rule) }

                authorize.anyRequest().denyAll()
            }

        customizeHttp(http)

        routeSecurityPolicy.logoutUrl?.let { logoutUrl ->
            http.logout { logout ->
                logout
                    .logoutUrl(logoutUrl)
                    .logoutSuccessHandler(HttpStatusReturningLogoutSuccessHandler(HttpStatus.NO_CONTENT))
            }
        } ?: http.logout(AbstractHttpConfigurer<*, *>::disable)

        return http.build()
    }
}

private fun AuthorizeHttpRequestsConfigurer<HttpSecurity>.AuthorizationManagerRequestMatcherRegistry.applyRouteRule(
    rule: RouteAuthorizationRule,
) {
    val matcher =
        when (rule.route.method) {
            null -> requestMatchers(rule.route.pattern)
            else -> requestMatchers(rule.route.method.toHttpMethod(), rule.route.pattern)
        }

    when (val access = rule.access) {
        RouteAccess.Authenticated -> matcher.authenticated()
        RouteAccess.DenyAll -> matcher.denyAll()
        is RouteAccess.HasAnyRole -> matcher.hasAnyRole(*access.roles.toTypedArray())
        is RouteAccess.HasRole -> matcher.hasRole(access.role)
        RouteAccess.PermitAll -> matcher.permitAll()
    }
}

private fun RouteMatcher.toRequestMatcher(): PathPatternRequestMatcher =
    when (method) {
        null -> PathPatternRequestMatcher.pathPattern(pattern)
        else -> PathPatternRequestMatcher.pathPattern(method.toHttpMethod(), pattern)
    }

private fun RouteMethod.toHttpMethod(): HttpMethod = HttpMethod.valueOf(name)
