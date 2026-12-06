package com.hiringapp.employer.controller

import com.hiringapp.employer.controller.job.EmployerJobController
import com.hiringapp.employer.exception.job.CompanyAccessDeniedException
import com.hiringapp.employer.exception.job.CompanyNotFoundException
import com.hiringapp.employer.exception.job.InvalidJobTransitionException
import com.hiringapp.employer.exception.job.JobAccessDeniedException
import com.hiringapp.employer.exception.job.JobNotFoundException
import com.hiringapp.employer.exception.job.JobValidationException
import com.hiringapp.employer.exception.job.SkillNotFoundException
import com.hiringapp.shared.web.problem.SharedRestExceptionHandler
import org.springframework.http.HttpStatus
import org.springframework.http.ProblemDetail
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice

@RestControllerAdvice(assignableTypes = [EmployerJobController::class])
class JobExceptionHandler : SharedRestExceptionHandler() {
    @ExceptionHandler(MethodArgumentNotValidException::class)
    fun handleValidationError(exception: MethodArgumentNotValidException): ProblemDetail =
        problemDetail(
            status = HttpStatus.BAD_REQUEST,
            title = "Validation error",
            detail = "The request body contains invalid or missing fields.",
        )

    @ExceptionHandler(CompanyNotFoundException::class, JobNotFoundException::class, SkillNotFoundException::class)
    fun handleNotFound(exception: RuntimeException): ProblemDetail =
        problemDetail(
            status = HttpStatus.NOT_FOUND,
            title = "Not found",
            detail = exception.message ?: "Resource not found",
        )

    @ExceptionHandler(CompanyAccessDeniedException::class, JobAccessDeniedException::class)
    fun handleAccessDenied(exception: RuntimeException): ProblemDetail =
        problemDetail(
            status = HttpStatus.FORBIDDEN,
            title = "Access denied",
            detail = exception.message ?: "Access denied",
        )

    @ExceptionHandler(InvalidJobTransitionException::class)
    fun handleInvalidTransition(exception: InvalidJobTransitionException): ProblemDetail =
        problemDetail(
            status = HttpStatus.CONFLICT,
            title = "Invalid status transition",
            detail = exception.message ?: "Invalid status transition",
        )

    @ExceptionHandler(JobValidationException::class)
    fun handleJobValidation(exception: JobValidationException): ProblemDetail =
        problemDetail(
            status = HttpStatus.BAD_REQUEST,
            title = "Job validation error",
            detail = exception.message ?: "Job validation failed",
        )
}
