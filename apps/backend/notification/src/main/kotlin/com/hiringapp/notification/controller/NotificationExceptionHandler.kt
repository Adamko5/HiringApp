package com.hiringapp.notification.controller

import com.hiringapp.notification.exception.NotificationValidationException
import com.hiringapp.shared.web.problem.SharedRestExceptionHandler
import org.springframework.http.HttpStatus
import org.springframework.http.ProblemDetail
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice

@RestControllerAdvice(
    assignableTypes = [
        NotificationController::class,
        NotificationPreferenceController::class,
        InternalNotificationController::class,
    ],
)
class NotificationExceptionHandler : SharedRestExceptionHandler() {
    @ExceptionHandler(MethodArgumentNotValidException::class)
    fun handleValidationError(exception: MethodArgumentNotValidException): ProblemDetail =
        problemDetail(
            status = HttpStatus.BAD_REQUEST,
            title = "Validation error",
            detail = "The request body contains invalid or missing fields.",
        )

    @ExceptionHandler(NotificationValidationException::class)
    fun handleNotificationValidation(exception: NotificationValidationException): ProblemDetail =
        problemDetail(
            status = HttpStatus.BAD_REQUEST,
            title = "Notification validation error",
            detail = exception.message ?: "Notification validation failed.",
        )
}
