package com.hiringapp.shared.observability.servlet

import com.hiringapp.shared.observability.RequestId
import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.slf4j.LoggerFactory
import org.slf4j.MDC
import org.springframework.http.HttpStatus
import org.springframework.web.filter.OncePerRequestFilter
import java.time.Duration

class ServletHttpRequestLoggingFilter : OncePerRequestFilter() {
    private val log = LoggerFactory.getLogger(javaClass)

    override fun doFilterInternal(
        request: HttpServletRequest,
        response: HttpServletResponse,
        filterChain: FilterChain,
    ) {
        val requestId = RequestId.resolve(request.getHeader(RequestId.HEADER_NAME))
        val startNanos = System.nanoTime()

        request.setAttribute(RequestId.REQUEST_ATTRIBUTE, requestId)
        response.setHeader(RequestId.HEADER_NAME, requestId)

        MDC.putCloseable(RequestId.MDC_KEY, requestId).use {
            var responseStatus = HttpStatus.OK.value()

            try {
                filterChain.doFilter(request, response)
                responseStatus = response.status
            } catch (exception: Exception) {
                responseStatus = response.status.takeIf { status -> status > 0 }
                    ?: HttpStatus.INTERNAL_SERVER_ERROR.value()
                throw exception
            } finally {
                val durationMs = Duration.ofNanos(System.nanoTime() - startNanos).toMillis()
                logRequest(request, responseStatus, durationMs, requestId)
            }
        }
    }

    private fun logRequest(
        request: HttpServletRequest,
        responseStatus: Int,
        durationMs: Long,
        requestId: String,
    ) {
        val path = buildRequestPath(request)

        if (path == "/actuator/health" || path == "/actuator/info") {
            log.debug(
                "http_request requestId={} method={} path={} status={} durationMs={}",
                requestId,
                request.method,
                path,
                responseStatus,
                durationMs,
            )
            return
        }

        log.info(
            "http_request requestId={} method={} path={} status={} durationMs={}",
            requestId,
            request.method,
            path,
            responseStatus,
            durationMs,
        )
    }

    private fun buildRequestPath(request: HttpServletRequest): String {
        val queryString = request.queryString

        return if (queryString.isNullOrBlank()) {
            request.requestURI
        } else {
            "${request.requestURI}?$queryString"
        }
    }
}
