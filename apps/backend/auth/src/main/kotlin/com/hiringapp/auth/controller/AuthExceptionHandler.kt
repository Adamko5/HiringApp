package com.hiringapp.auth.controller

import com.hiringapp.auth.exception.AccountDisabledException
import com.hiringapp.auth.exception.AuthAuthenticationException
import com.hiringapp.auth.exception.EmailAlreadyExistsException
import com.hiringapp.auth.exception.InvalidCredentialsException
import com.hiringapp.shared.web.problem.SharedRestExceptionHandler
import org.springframework.http.HttpStatus
import org.springframework.http.ProblemDetail
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice

@RestControllerAdvice(assignableTypes = [AuthController::class])
class AuthExceptionHandler : SharedRestExceptionHandler() {
    @ExceptionHandler(AuthAuthenticationException::class)
    fun handleAuthenticationException(exception: AuthAuthenticationException): ProblemDetail {
        SecurityContextHolder.clearContext()

        return when (exception) {
            is AccountDisabledException -> {
                problemDetail(
                    status = HttpStatus.FORBIDDEN,
                    title = "Account disabled",
                    detail = "This account is disabled.",
                )
            }

            is InvalidCredentialsException -> {
                problemDetail(
                    status = HttpStatus.UNAUTHORIZED,
                    title = "Authentication failed",
                    detail = "Invalid email or password.",
                )
            }
        }
    }

    @ExceptionHandler(EmailAlreadyExistsException::class)
    fun handleEmailAlreadyExistsException(exception: EmailAlreadyExistsException): ProblemDetail =
        problemDetail(
            status = HttpStatus.CONFLICT,
            title = "Email already exists",
            detail = exception.message!!,
        )
}
