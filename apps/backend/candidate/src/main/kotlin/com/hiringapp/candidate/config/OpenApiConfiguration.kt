package com.hiringapp.candidate.config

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
    fun candidateOpenApi(): OpenAPI =
        HiringAppOpenApiFactory.create(
            title = "HiringApp Candidate API",
            description = "Candidate workspace and profile management endpoints for HiringApp.",
        )
}
