package com.hiringapp.gateway.config

import com.hiringapp.shared.auth.RoleCode
import com.hiringapp.shared.auth.UserAccountStatus
import com.hiringapp.shared.auth.internal.InternalTokenHeaders
import com.hiringapp.shared.auth.internal.InternalTokenService
import com.hiringapp.shared.observability.RequestId
import org.springframework.beans.factory.annotation.Value
import org.springframework.cloud.gateway.filter.GatewayFilterChain
import org.springframework.cloud.gateway.filter.GlobalFilter
import org.springframework.cloud.gateway.route.Route
import org.springframework.cloud.gateway.support.ServerWebExchangeUtils
import org.springframework.core.Ordered
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Component
import org.springframework.web.reactive.function.client.WebClient
import org.springframework.web.server.ServerWebExchange
import reactor.core.publisher.Mono
import java.util.UUID

@Component
class AuthenticatedUserRelayFilter(
    @Value("\${app.services.auth.base-url}")
    authServiceBaseUrl: String,
    private val internalTokenService: InternalTokenService,
) : GlobalFilter,
    Ordered {
    private val webClient = WebClient.builder().baseUrl(authServiceBaseUrl).build()

    override fun getOrder(): Int = -10

    override fun filter(
        exchange: ServerWebExchange,
        chain: GatewayFilterChain,
    ): Mono<Void> {
        val route = exchange.getAttribute<Route>(ServerWebExchangeUtils.GATEWAY_ROUTE_ATTR) ?: return chain.filter(exchange)
        if (!route.requiresAuthenticatedUserRelay()) {
            return chain.filter(exchange)
        }

        val sanitizedExchange = exchange.sanitizedForForwarding()
        val tokenService = internalTokenService
        return resolveAuthenticatedUser(exchange)
            .map { authenticatedUser -> sanitizedExchange.withAuthenticatedUser(authenticatedUser, tokenService) }
            .defaultIfEmpty(sanitizedExchange)
            .flatMap(chain::filter)
            .onErrorResume {
                sanitizedExchange.response.statusCode = HttpStatus.SERVICE_UNAVAILABLE
                sanitizedExchange.response.setComplete()
            }
    }

    private fun resolveAuthenticatedUser(exchange: ServerWebExchange): Mono<GatewayAuthenticatedUser> {
        val cookie = exchange.request.headers.getFirst(HttpHeaders.COOKIE)
        if (cookie.isNullOrBlank()) {
            return Mono.empty()
        }

        val requestId = exchange.request.headers.getFirst(RequestId.HEADER_NAME)

        return webClient
            .get()
            .uri("/api/auth/me")
            .headers { headers ->
                headers.set(HttpHeaders.COOKIE, cookie)
                if (!requestId.isNullOrBlank()) {
                    headers.set(RequestId.HEADER_NAME, requestId)
                }
            }.exchangeToMono { response ->
                when (response.statusCode()) {
                    HttpStatus.OK -> response.bodyToMono(GatewayAuthenticatedUser::class.java)
                    HttpStatus.UNAUTHORIZED -> Mono.empty()
                    else -> response.createException().flatMap { error -> Mono.error<GatewayAuthenticatedUser>(error) }
                }
            }
    }
}

private fun Route.requiresAuthenticatedUserRelay(): Boolean = id != "auth-service"

private fun ServerWebExchange.sanitizedForForwarding(): ServerWebExchange {
    val request =
        request
            .mutate()
            .headers { headers ->
                headers.remove(InternalTokenHeaders.INTERNAL_TOKEN)
            }.build()

    return mutate().request(request).build()
}

private fun ServerWebExchange.withAuthenticatedUser(
    authenticatedUser: GatewayAuthenticatedUser,
    tokenService: InternalTokenService,
): ServerWebExchange {
    val roles = authenticatedUser.roles.map { RoleCode.valueOf(it) }.toSet()
    val status = UserAccountStatus.valueOf(authenticatedUser.status)

    val token =
        tokenService.createToken(
            userId = UUID.fromString(authenticatedUser.userId),
            email = authenticatedUser.email,
            displayName = authenticatedUser.displayName,
            roles = roles,
            status = status,
        )

    val request =
        request
            .mutate()
            .headers { headers ->
                headers.set(InternalTokenHeaders.INTERNAL_TOKEN, token)
            }.build()

    return mutate().request(request).build()
}

private data class GatewayAuthenticatedUser(
    val userId: String,
    val email: String,
    val displayName: String,
    val roles: List<String>,
    val status: String,
)
