package com.hiringapp.notification.config

import com.hiringapp.shared.auth.internal.InternalTokenConfiguration
import com.hiringapp.shared.auth.internal.InternalTokenService
import com.hiringapp.shared.observability.servlet.BaseServletObservabilityConfiguration
import com.hiringapp.shared.security.servlet.BaseServletSecurityConfiguration
import com.hiringapp.shared.security.servlet.InternalJwtAuthenticationFilter
import org.springframework.context.annotation.Configuration
import org.springframework.context.annotation.Import
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity
import org.springframework.security.config.http.SessionCreationPolicy
import org.springframework.security.web.authentication.AnonymousAuthenticationFilter

@Configuration(proxyBeanMethods = false)
@EnableWebSecurity
@Import(BaseServletObservabilityConfiguration::class, InternalTokenConfiguration::class)
class SecurityConfig(
    private val internalTokenService: InternalTokenService,
) : BaseServletSecurityConfiguration(NotificationRouteSecurityPolicy) {
    override fun sessionCreationPolicy(): SessionCreationPolicy = SessionCreationPolicy.STATELESS

    override fun customizeHttp(http: HttpSecurity) {
        http.addFilterBefore(
            InternalJwtAuthenticationFilter(internalTokenService),
            AnonymousAuthenticationFilter::class.java,
        )
    }
}
