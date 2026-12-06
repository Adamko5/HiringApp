package com.hiringapp.shared.web.openapi

import io.swagger.v3.oas.models.media.Content
import io.swagger.v3.oas.models.media.MediaType
import io.swagger.v3.oas.models.media.Schema
import io.swagger.v3.oas.models.responses.ApiResponse
import org.springframework.http.ProblemDetail
import kotlin.reflect.KClass
import org.springframework.http.MediaType as SpringMediaType

object HiringAppOpenApiResponses {
    private const val PROBLEM_MEDIA_TYPE: String = SpringMediaType.APPLICATION_PROBLEM_JSON_VALUE
    private const val SUCCESS_MEDIA_TYPE: String = SpringMediaType.APPLICATION_JSON_VALUE

    fun problem(
        description: String,
        status: Int,
    ): Pair<String, ApiResponse> = status.toString() to jsonResponse(description, ProblemDetail::class, PROBLEM_MEDIA_TYPE)

    fun success(
        description: String,
        implementation: KClass<*>,
        status: Int = 200,
    ): Pair<String, ApiResponse> = status.toString() to jsonResponse(description, implementation, SUCCESS_MEDIA_TYPE)

    private fun jsonResponse(
        description: String,
        implementation: KClass<*>,
        mediaType: String,
    ): ApiResponse =
        ApiResponse()
            .description(description)
            .content(
                Content().addMediaType(
                    mediaType,
                    MediaType().schema(schemaReference(implementation)),
                ),
            )

    private fun schemaReference(implementation: KClass<*>): Schema<Any> =
        Schema<Any>().`$ref`("#/components/schemas/${requireNotNull(implementation.simpleName)}")
}
