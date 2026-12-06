package com.hiringapp.shared.web.openapi

import com.hiringapp.shared.web.openapi.annotation.ProblemResponse
import com.hiringapp.shared.web.openapi.annotation.SuccessResponse
import io.swagger.v3.oas.models.Operation
import io.swagger.v3.oas.models.responses.ApiResponse
import io.swagger.v3.oas.models.responses.ApiResponses
import org.springdoc.core.customizers.OperationCustomizer
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.core.annotation.AnnotatedElementUtils
import org.springframework.web.method.HandlerMethod

@Configuration(proxyBeanMethods = false)
class HiringAppOpenApiAnnotationConfiguration {
    @Bean
    fun hiringAppOpenApiOperationCustomizer(): OperationCustomizer =
        OperationCustomizer { operation: Operation, handlerMethod: HandlerMethod ->
            val responses = operation.responses ?: ApiResponses().also { operation.responses = it }

            findSuccessResponses(handlerMethod).forEach { annotation ->
                val (status, response) =
                    HiringAppOpenApiResponses.success(
                        description = annotation.description,
                        implementation = annotation.implementation,
                        status = annotation.status,
                    )

                addGeneratedResponse(responses, status, response)
            }

            findProblemResponses(handlerMethod).forEach { annotation ->
                val (status, response) =
                    HiringAppOpenApiResponses.problem(
                        description = annotation.description,
                        status = annotation.status,
                    )

                addGeneratedResponse(responses, status, response)
            }

            operation
        }

    private fun addGeneratedResponse(
        responses: ApiResponses,
        status: String,
        response: ApiResponse,
    ) {
        val existingResponse = responses[status]

        if (existingResponse != null && !isGeneratedWildcardResponse(existingResponse)) {
            return
        }

        responses.addApiResponse(status, response)
    }

    private fun isGeneratedWildcardResponse(response: ApiResponse): Boolean = response.content?.keys == setOf("*/*")

    private fun findProblemResponses(handlerMethod: HandlerMethod): Set<ProblemResponse> =
        LinkedHashSet<ProblemResponse>().apply {
            addAll(AnnotatedElementUtils.findMergedRepeatableAnnotations(handlerMethod.method, ProblemResponse::class.java))
            addAll(AnnotatedElementUtils.findMergedRepeatableAnnotations(handlerMethod.beanType, ProblemResponse::class.java))
        }

    private fun findSuccessResponses(handlerMethod: HandlerMethod): Set<SuccessResponse> =
        LinkedHashSet<SuccessResponse>().apply {
            addAll(AnnotatedElementUtils.findMergedRepeatableAnnotations(handlerMethod.method, SuccessResponse::class.java))
            addAll(AnnotatedElementUtils.findMergedRepeatableAnnotations(handlerMethod.beanType, SuccessResponse::class.java))
        }
}
