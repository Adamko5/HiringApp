package com.hiringapp.employer.controller

import com.hiringapp.employer.controller.profile.EmployerProfileController
import com.hiringapp.employer.exception.profile.EmployerProfileNotFoundException
import com.hiringapp.shared.web.problem.SharedRestExceptionHandler
import org.springframework.http.HttpStatus
import org.springframework.http.ProblemDetail
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice

@RestControllerAdvice(assignableTypes = [EmployerProfileController::class])
class EmployerProfileExceptionHandler : SharedRestExceptionHandler() {
    @ExceptionHandler(EmployerProfileNotFoundException::class)
    fun handleProfileNotFound(exception: EmployerProfileNotFoundException): ProblemDetail =
        problemDetail(
            status = HttpStatus.NOT_FOUND,
            title = "Employer profile not found",
            detail = exception.message ?: "Employer profile was not found.",
        )
}
