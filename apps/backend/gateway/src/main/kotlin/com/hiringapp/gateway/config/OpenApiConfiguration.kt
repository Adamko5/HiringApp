package com.hiringapp.gateway.config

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
    fun gatewayOpenApi(): OpenAPI =
        HiringAppOpenApiFactory.create(
            title = "HiringApp Gateway API",
            description = "Edge routing and aggregation endpoints for HiringApp.",
        )
}
