package com.hiringapp.employer.config

import com.hiringapp.shared.web.openapi.HiringAppOpenApiAnnotationConfiguration
import com.hiringapp.shared.web.openapi.HiringAppOpenApiFactory
import io.swagger.v3.oas.models.OpenAPI
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.context.annotation.Import

@Configuration(proxyBeanMethods = false)
@Import(HiringAppOpenApiAnnotationConfiguration::class)
class OpenApiConfiguration {
    @Bean
    fun employerOpenApi(): OpenAPI =
        HiringAppOpenApiFactory.create(
            title = "HiringApp Employer API",
            description = "Employer workspace and hiring management endpoints for HiringApp.",
        )
}
