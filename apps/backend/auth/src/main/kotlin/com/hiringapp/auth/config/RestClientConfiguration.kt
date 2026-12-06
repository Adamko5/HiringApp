package com.hiringapp.auth.config

import org.slf4j.LoggerFactory
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.context.annotation.Profile
import org.springframework.http.client.ClientHttpRequestInterceptor
import org.springframework.web.client.RestClient

/**
 * Provides a [RestClient.Builder] bean for downstream HTTP clients such as
 * [com.hiringapp.auth.client.ProfileProvisioningClient].
 *
 * Spring Boot auto-configures this bean only when `spring-web` is on the
 * classpath together with certain conditions.  By declaring it explicitly
 * here we ensure it is always available for auth's internal-service calls.
 */
@Configuration(proxyBeanMethods = false)
@Profile("!openapi")
class RestClientConfiguration {
    private val log = LoggerFactory.getLogger(javaClass)

    @Bean
    fun restClientBuilder(): RestClient.Builder {
        val loggingInterceptor =
            ClientHttpRequestInterceptor { request, body, execution ->
                log.info(
                    "Outgoing HTTP {} {} with body length={}, headers={}",
                    request.method,
                    request.uri,
                    body?.size ?: 0,
                    request.headers,
                )
                val response = execution.execute(request, body)
                log.info("Outgoing HTTP response status={} for {} {}", response.statusCode, request.method, request.uri)
                response
            }
        return RestClient.builder().requestInterceptor(loggingInterceptor)
    }
}
