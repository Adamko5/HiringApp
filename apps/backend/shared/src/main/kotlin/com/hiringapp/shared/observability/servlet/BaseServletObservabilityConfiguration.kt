package com.hiringapp.shared.observability.servlet

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration(proxyBeanMethods = false)
open class BaseServletObservabilityConfiguration {
    @Bean
    fun servletHttpRequestLoggingFilter(): ServletHttpRequestLoggingFilter = ServletHttpRequestLoggingFilter()
}
