package com.hiringapp.candidate.controller

import com.hiringapp.candidate.controller.internal.CandidateInternalController
import com.hiringapp.shared.web.problem.SharedRestExceptionHandler
import org.springframework.http.HttpStatus
import org.springframework.http.ProblemDetail
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice

@RestControllerAdvice(assignableTypes = [CandidateInternalController::class])
class CandidateInternalExceptionHandler : SharedRestExceptionHandler() {
    @ExceptionHandler(MethodArgumentNotValidException::class)
    fun handleValidationError(exception: MethodArgumentNotValidException): ProblemDetail =
        problemDetail(
            status = HttpStatus.BAD_REQUEST,
            title = "Validation error",
            detail = "The request body contains invalid or missing fields.",
        )
}
