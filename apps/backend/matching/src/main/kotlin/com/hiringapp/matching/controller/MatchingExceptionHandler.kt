package com.hiringapp.matching.controller

import com.hiringapp.shared.web.problem.SharedRestExceptionHandler
import org.springframework.http.HttpStatus
import org.springframework.http.ProblemDetail
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.web.client.RestClientException
import org.springframework.web.client.RestClientResponseException

@RestControllerAdvice(assignableTypes = [EmployerDashboardController::class, EmployerReviewController::class])
class MatchingExceptionHandler : SharedRestExceptionHandler() {
    @ExceptionHandler(NoSuchElementException::class)
    fun handleNotFound(exception: NoSuchElementException): ProblemDetail =
        problemDetail(
            status = HttpStatus.NOT_FOUND,
            title = "Not found",
            detail = exception.message ?: "Resource not found",
        )

    @ExceptionHandler(RestClientResponseException::class)
    fun handleDownstreamResponse(exception: RestClientResponseException): ProblemDetail {
        val status = exception.statusCode
        val detail = exception.responseBodyAsString.takeIf { it.isNotBlank() } ?: "A downstream service rejected the request"
        return problemDetail(
            status = status,
            title = if (status.is4xxClientError) "Matching request rejected" else "Matching dependency unavailable",
            detail = detail,
        )
    }

    @ExceptionHandler(IllegalArgumentException::class)
    fun handleBadRequest(exception: IllegalArgumentException): ProblemDetail =
        problemDetail(
            status = HttpStatus.BAD_REQUEST,
            title = "Invalid request",
            detail = exception.message ?: "The request body or parameters are invalid",
        )

    @ExceptionHandler(IllegalStateException::class)
    fun handleState(exception: IllegalStateException): ProblemDetail {
        val message = exception.message ?: ""
        val (status, title) =
            when {
                message.contains("version", ignoreCase = true) ->
                    HttpStatus.CONFLICT to "Conflict"
                message.contains("company", ignoreCase = true) ||
                    message.contains("Viewer", ignoreCase = true) ||
                    message.contains("permission", ignoreCase = true) ||
                    message.contains("Member", ignoreCase = true) ->
                    HttpStatus.FORBIDDEN to "Access denied"
                else ->
                    HttpStatus.INTERNAL_SERVER_ERROR to "Unexpected state"
            }
        return problemDetail(status = status, title = title, detail = message)
    }

    @ExceptionHandler(RestClientException::class)
    fun handleDownstream(exception: RestClientException): ProblemDetail =
        problemDetail(
            status = HttpStatus.BAD_GATEWAY,
            title = "Matching dependency unavailable",
            detail = exception.message ?: "A downstream service is unavailable",
        )
}
