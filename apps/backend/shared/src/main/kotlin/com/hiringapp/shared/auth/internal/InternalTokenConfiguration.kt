package com.hiringapp.shared.auth.internal

import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

/**
 * Wires [InternalTokenService] as a Spring bean, reading the shared secret
 * from the `app.auth.internal-token-secret` configuration property.
 *
 * All downstream services that validate internal gateway tokens need this
 * bean on their classpath.
 */
@Configuration(proxyBeanMethods = false)
class InternalTokenConfiguration {

    @Bean
    fun internalTokenService(
        @Value("\${app.auth.internal-token-secret}")
        secret: String,
    ): InternalTokenService = InternalTokenService(secret)
}
