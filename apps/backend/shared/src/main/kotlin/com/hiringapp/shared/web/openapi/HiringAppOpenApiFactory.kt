package com.hiringapp.shared.web.openapi

import io.swagger.v3.oas.models.Components
import io.swagger.v3.oas.models.OpenAPI
import io.swagger.v3.oas.models.info.Info
import io.swagger.v3.oas.models.media.IntegerSchema
import io.swagger.v3.oas.models.media.MapSchema
import io.swagger.v3.oas.models.media.ObjectSchema
import io.swagger.v3.oas.models.media.Schema
import io.swagger.v3.oas.models.media.StringSchema
import io.swagger.v3.oas.models.security.SecurityScheme

object HiringAppOpenApiFactory {
    const val SESSION_COOKIE_SECURITY_SCHEME: String = "sessionCookie"

    private const val SESSION_COOKIE_NAME: String = "HIRINGAPP_SESSION"
    private const val DEFAULT_API_VERSION: String = "v1"
    private const val PROBLEM_DETAIL_SCHEMA_NAME: String = "ProblemDetail"

    fun create(
        title: String,
        description: String,
        version: String = DEFAULT_API_VERSION,
    ): OpenAPI =
        OpenAPI()
            .info(
                Info()
                    .title(title)
                    .version(version)
                    .description(description),
            ).components(
                Components()
                    .addSchemas(PROBLEM_DETAIL_SCHEMA_NAME, problemDetailSchema())
                    .addSecuritySchemes(
                        SESSION_COOKIE_SECURITY_SCHEME,
                        SecurityScheme()
                            .type(SecurityScheme.Type.APIKEY)
                            .`in`(SecurityScheme.In.COOKIE)
                            .name(SESSION_COOKIE_NAME),
                    ),
            )

    private fun problemDetailSchema(): Schema<Any> =
        ObjectSchema()
            .addProperty("type", StringSchema().format("uri"))
            .addProperty("title", StringSchema())
            .addProperty("status", IntegerSchema().format("int32"))
            .addProperty("detail", StringSchema())
            .addProperty("instance", StringSchema().format("uri"))
            .addProperty("properties", MapSchema())
}
