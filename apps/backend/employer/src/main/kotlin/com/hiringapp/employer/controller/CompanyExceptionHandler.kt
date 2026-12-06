package com.hiringapp.employer.controller

import com.hiringapp.employer.controller.company.CompanyController
import com.hiringapp.employer.exception.job.CompanyAccessDeniedException
import com.hiringapp.employer.exception.job.CompanyNotFoundException
import com.hiringapp.employer.exception.job.CompanyValidationException
import com.hiringapp.shared.web.problem.SharedRestExceptionHandler
import org.springframework.http.HttpStatus
import org.springframework.http.ProblemDetail
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice

@RestControllerAdvice(assignableTypes = [CompanyController::class])
class CompanyExceptionHandler : SharedRestExceptionHandler() {
    @ExceptionHandler(MethodArgumentNotValidException::class)
    fun handleValidationError(exception: MethodArgumentNotValidException): ProblemDetail =
        problemDetail(
            status = HttpStatus.BAD_REQUEST,
            title = "Validation error",
            detail = "The request body contains invalid or missing fields.",
        )

    @ExceptionHandler(CompanyNotFoundException::class)
    fun handleNotFound(exception: CompanyNotFoundException): ProblemDetail =
        problemDetail(
            status = HttpStatus.NOT_FOUND,
            title = "Company not found",
            detail = exception.message ?: "Company was not found.",
        )

    @ExceptionHandler(CompanyAccessDeniedException::class)
    fun handleAccessDenied(exception: CompanyAccessDeniedException): ProblemDetail =
        problemDetail(
            status = HttpStatus.FORBIDDEN,
            title = "Company access denied",
            detail = exception.message ?: "Company access denied.",
        )

    @ExceptionHandler(CompanyValidationException::class)
    fun handleCompanyValidation(exception: CompanyValidationException): ProblemDetail =
        problemDetail(
            status = HttpStatus.BAD_REQUEST,
            title = "Company validation error",
            detail = exception.message ?: "Company validation failed.",
        )
}
