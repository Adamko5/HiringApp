package com.hiringapp.gateway

import com.sun.net.httpserver.HttpExchange
import com.sun.net.httpserver.HttpHandler
import com.sun.net.httpserver.HttpServer
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.web.server.LocalServerPort
import org.springframework.test.context.DynamicPropertyRegistry
import org.springframework.test.context.DynamicPropertySource
import org.springframework.test.web.reactive.server.WebTestClient
import java.net.InetSocketAddress
import java.nio.charset.StandardCharsets
import java.util.concurrent.atomic.AtomicReference

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class GatewayRoutingIntegrationTest {
    @LocalServerPort
    private var port = 0

    @Test
    fun `answers CORS preflight requests for the configured frontend origin`() {
        WebTestClient
            .bindToServer()
            .baseUrl("http://localhost:$port")
            .build()
            .options()
            .uri("/api/auth/me")
            .header("Origin", FRONTEND_ORIGIN)
            .header("Access-Control-Request-Method", "GET")
            .header("Access-Control-Request-Headers", "content-type")
            .exchange()
            .expectStatus()
            .isOk
            .expectHeader()
            .valueEquals("Access-Control-Allow-Origin", FRONTEND_ORIGIN)
            .expectHeader()
            .valueEquals("Access-Control-Allow-Credentials", "true")
            .expectHeader()
            .value("Access-Control-Allow-Methods") { value ->
                assertThat(value).contains("GET")
            }
    }

    @Test
    fun `routes auth requests to the auth service`() {
        val observedPath = AtomicReference<String>()
        val observedCookieHeader = AtomicReference<String?>()
        val observedRequestIdHeader = AtomicReference<String?>()
        val webTestClient = WebTestClient.bindToServer().baseUrl("http://localhost:$port").build()

        val context =
            downstreamServer.createContext(
                "/api/auth/me",
                RecordingHandler(observedPath, observedCookieHeader, observedRequestIdHeader),
            )

        try {
            val requestId = "request-id-from-browser"

            webTestClient
                .get()
                .uri("/api/auth/me")
                .header("X-Request-Id", requestId)
                .cookie("HIRINGAPP_SESSION", "demo-session")
                .exchange()
                .expectStatus()
                .isOk
                .expectHeader()
                .valueEquals("X-Request-Id", requestId)
                .expectBody()
                .jsonPath("$.email")
                .isEqualTo("admin@example.com")
                .jsonPath("$.roles[0]")
                .isEqualTo("ADMINISTRATOR")

            assertThat(observedPath.get()).isEqualTo("/api/auth/me")
            assertThat(observedCookieHeader.get()).contains("HIRINGAPP_SESSION=demo-session")
            assertThat(observedRequestIdHeader.get()).isEqualTo(requestId)
        } finally {
            downstreamServer.removeContext(context.path)
        }
    }

    @Test
    fun `routes matching requests to the matching service`() {
        val observedPath = AtomicReference<String>()
        val observedCookieHeader = AtomicReference<String?>()
        val observedRequestIdHeader = AtomicReference<String?>()
        val webTestClient = WebTestClient.bindToServer().baseUrl("http://localhost:$port").build()

        val authContext =
            downstreamServer.createContext(
                "/api/auth/me",
                RecordingHandler(
                    observedPath = AtomicReference(),
                    observedCookieHeader = AtomicReference(),
                    observedRequestIdHeader = AtomicReference(),
                ),
            )
        val matchingContext =
            downstreamServer.createContext(
                "/api/matching/employer/dashboard",
                RecordingHandler(observedPath, observedCookieHeader, observedRequestIdHeader),
            )

        try {
            webTestClient
                .get()
                .uri("/api/matching/employer/dashboard")
                .cookie("HIRINGAPP_SESSION", "demo-session")
                .exchange()
                .expectStatus()
                .isOk

            assertThat(observedPath.get()).isEqualTo("/api/matching/employer/dashboard")
            assertThat(observedCookieHeader.get()).contains("HIRINGAPP_SESSION=demo-session")
            assertThat(observedRequestIdHeader.get()).isNotBlank()
        } finally {
            downstreamServer.removeContext(matchingContext.path)
            downstreamServer.removeContext(authContext.path)
        }
    }

    @Test
    fun `generates a request id when the caller does not send one`() {
        val observedRequestIdHeader = AtomicReference<String?>()
        val webTestClient = WebTestClient.bindToServer().baseUrl("http://localhost:$port").build()

        val context =
            downstreamServer.createContext(
                "/api/auth/me",
                RecordingHandler(
                    observedPath = AtomicReference(),
                    observedCookieHeader = AtomicReference(),
                    observedRequestIdHeader = observedRequestIdHeader,
                ),
            )

        try {
            val response =
                webTestClient
                    .get()
                    .uri("/api/auth/me")
                    .exchange()
                    .expectStatus()
                    .isOk
                    .returnResult(String::class.java)
            val responseRequestId = response.responseHeaders.getFirst("X-Request-Id")

            assertThat(responseRequestId).isNotBlank()
            assertThat(observedRequestIdHeader.get()).isEqualTo(responseRequestId)
        } finally {
            downstreamServer.removeContext(context.path)
        }
    }

    private class RecordingHandler(
        private val observedPath: AtomicReference<String>,
        private val observedCookieHeader: AtomicReference<String?>,
        private val observedRequestIdHeader: AtomicReference<String?>,
    ) : HttpHandler {
        override fun handle(exchange: HttpExchange) {
            observedPath.set(exchange.requestURI.toString())
            observedCookieHeader.set(exchange.requestHeaders.getFirst("Cookie"))
            observedRequestIdHeader.set(exchange.requestHeaders.getFirst("X-Request-Id"))

            val responseBody =
                """
                {
                  "userId": "33333333-3333-4333-8333-333333333333",
                  "email": "admin@example.com",
                  "displayName": "Demo Administrator",
                  "roles": ["ADMINISTRATOR"],
                  "status": "ACTIVE"
                }
                """.trimIndent()
                    .toByteArray(StandardCharsets.UTF_8)

            exchange.responseHeaders.add("Content-Type", "application/json")
            exchange.sendResponseHeaders(200, responseBody.size.toLong())

            exchange.responseBody.use { outputStream ->
                outputStream.write(responseBody)
            }
        }
    }

    companion object {
        private const val FRONTEND_ORIGIN = "http://frontend.example.test"

        private lateinit var downstreamServer: HttpServer

        @JvmStatic
        @BeforeAll
        fun startDownstreamServer() {
            downstreamServer = HttpServer.create(InetSocketAddress(0), 0)
            downstreamServer.start()
        }

        @JvmStatic
        @AfterAll
        fun stopDownstreamServer() {
            downstreamServer.stop(0)
        }

        @JvmStatic
        @DynamicPropertySource
        fun registerDownstreamProperties(registry: DynamicPropertyRegistry) {
            registry.add("app.cors.allowed-origins") { FRONTEND_ORIGIN }
            registry.add("AUTH_SERVICE_URL") {
                "http://localhost:${downstreamServer.address.port}"
            }
            registry.add("MATCHING_SERVICE_URL") {
                "http://localhost:${downstreamServer.address.port}"
            }
            registry.add("app.auth.internal-token-secret") { "test-secret-for-gateway-tests" }
        }
    }
}
