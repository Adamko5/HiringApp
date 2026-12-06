package com.hiringapp.storage.config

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
    fun storageOpenApi(): OpenAPI =
        HiringAppOpenApiFactory.create(
            title = "HiringApp Storage API",
            description = "Private file upload, metadata, and download endpoints for HiringApp.",
        )
}
