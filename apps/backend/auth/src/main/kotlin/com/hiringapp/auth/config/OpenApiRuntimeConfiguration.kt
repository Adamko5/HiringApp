package com.hiringapp.auth.config

import com.hiringapp.auth.persistence.repository.EmailVerificationTokenRepository
import com.hiringapp.auth.persistence.repository.RoleRepository
import com.hiringapp.auth.persistence.repository.UserAccountRepository
import com.hiringapp.shared.web.openapi.openApiRestClientBuilder
import com.hiringapp.shared.web.openapi.openApiStub
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.context.annotation.Profile
import org.springframework.security.authentication.AuthenticationManager
import org.springframework.security.authentication.AuthenticationServiceException
import org.springframework.security.web.authentication.session.ChangeSessionIdAuthenticationStrategy
import org.springframework.security.web.authentication.session.SessionAuthenticationStrategy
import org.springframework.security.web.context.HttpSessionSecurityContextRepository
import org.springframework.security.web.context.SecurityContextRepository
import org.springframework.web.client.RestClient

@Configuration(proxyBeanMethods = false)
@Profile("openapi")
class OpenApiRuntimeConfiguration {
    @Bean
    fun userAccountRepository(): UserAccountRepository = openApiStub(UserAccountRepository::class.java)

    @Bean
    fun roleRepository(): RoleRepository = openApiStub(RoleRepository::class.java)

    @Bean
    fun emailVerificationTokenRepository(): EmailVerificationTokenRepository =
        openApiStub(EmailVerificationTokenRepository::class.java)

    @Bean
    fun restClientBuilder(): RestClient.Builder = openApiRestClientBuilder()

    @Bean
    fun authenticationManager(): AuthenticationManager =
        AuthenticationManager {
            throw AuthenticationServiceException("Authentication is disabled in the openapi profile.")
        }

    @Bean
    fun securityContextRepository(): SecurityContextRepository =
        HttpSessionSecurityContextRepository().apply {
            setDisableUrlRewriting(true)
        }

    @Bean
    fun sessionAuthenticationStrategy(): SessionAuthenticationStrategy = ChangeSessionIdAuthenticationStrategy()
}
