package com.hiringapp.gateway.config

import com.hiringapp.shared.observability.RequestId
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component
import org.springframework.web.server.ServerWebExchange
import org.springframework.web.server.WebFilter
import org.springframework.web.server.WebFilterChain
import reactor.core.publisher.Mono
import java.time.Duration

@Component
class GatewayRequestLoggingFilter : WebFilter {
    private val logger = LoggerFactory.getLogger(javaClass)

    override fun filter(
        exchange: ServerWebExchange,
        chain: WebFilterChain,
    ): Mono<Void> {
        val requestId = RequestId.resolve(exchange.request.headers.getFirst(RequestId.HEADER_NAME))
        val startNanos = System.nanoTime()
        val request =
            exchange.request
                .mutate()
                .headers { headers -> headers.set(RequestId.HEADER_NAME, requestId) }
                .build()
        val mutatedExchange = exchange.mutate().request(request).build()

        mutatedExchange.response.beforeCommit {
            mutatedExchange.response.headers.set(RequestId.HEADER_NAME, requestId)
            Mono.empty<Void>()
        }

        return chain
            .filter(mutatedExchange)
            .doFinally {
                val status = mutatedExchange.response.statusCode?.value() ?: 200
                val durationMs = Duration.ofNanos(System.nanoTime() - startNanos).toMillis()
                logRequest(mutatedExchange, requestId, status, durationMs)
            }
    }

    private fun logRequest(
        exchange: ServerWebExchange,
        requestId: String,
        status: Int,
        durationMs: Long,
    ) {
        val path = buildRequestPath(exchange)

        if (path == "/actuator/health" || path == "/actuator/info") {
            logger.debug(
                "http_request requestId={} method={} path={} status={} durationMs={}",
                requestId,
                exchange.request.method,
                path,
                status,
                durationMs,
            )
            return
        }

        logger.info(
            "http_request requestId={} method={} path={} status={} durationMs={}",
            requestId,
            exchange.request.method,
            path,
            status,
            durationMs,
        )
    }

    private fun buildRequestPath(exchange: ServerWebExchange): String {
        val query = exchange.request.uri.rawQuery
        val path =
            exchange.request.path
                .pathWithinApplication()
                .value()

        return if (query.isNullOrBlank()) {
            path
        } else {
            "$path?$query"
        }
    }
}
