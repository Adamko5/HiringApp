package com.hiringapp.matching.config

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
    fun matchingOpenApi(): OpenAPI =
        HiringAppOpenApiFactory.create(
            title = "HiringApp Matching API",
            description = "Matching and recommendation endpoints for HiringApp.",
        )
}
