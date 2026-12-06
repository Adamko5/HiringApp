package com.hiringapp.auth.config

import com.hiringapp.shared.auth.internal.InternalTokenConfiguration
import com.hiringapp.shared.observability.servlet.BaseServletObservabilityConfiguration
import com.hiringapp.shared.security.servlet.BaseServletSecurityConfiguration
import org.springframework.context.annotation.Configuration
import org.springframework.context.annotation.Import
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity

@Configuration(proxyBeanMethods = false)
@EnableWebSecurity
@Import(BaseServletObservabilityConfiguration::class, InternalTokenConfiguration::class)
class SecurityConfig : BaseServletSecurityConfiguration(AuthRouteSecurityPolicy)
