package com.hiringapp.auth.controller.openapi

import com.hiringapp.auth.controller.response.CurrentUserResponse
import com.hiringapp.shared.web.openapi.annotation.ProblemResponse
import com.hiringapp.shared.web.openapi.annotation.SuccessResponse
import kotlin.annotation.AnnotationRetention.RUNTIME
import kotlin.annotation.AnnotationTarget.ANNOTATION_CLASS
import kotlin.annotation.AnnotationTarget.FUNCTION

@Target(FUNCTION, ANNOTATION_CLASS)
@Retention(RUNTIME)
@SuccessResponse(
    description = "Authenticated user",
    implementation = CurrentUserResponse::class,
)
annotation class AuthenticatedUserSuccessResponse

@Target(FUNCTION, ANNOTATION_CLASS)
@Retention(RUNTIME)
@SuccessResponse(
    description = "Current authenticated user",
    implementation = CurrentUserResponse::class,
)
annotation class CurrentAuthenticatedUserSuccessResponse

@Target(FUNCTION, ANNOTATION_CLASS)
@Retention(RUNTIME)
@ProblemResponse(status = 400, description = "Invalid login request")
@ProblemResponse(status = 401, description = "Invalid credentials")
@ProblemResponse(status = 403, description = "Disabled account")
annotation class LoginProblemResponses

@Target(FUNCTION, ANNOTATION_CLASS)
@Retention(RUNTIME)
@ProblemResponse(status = 401, description = "No authenticated session")
annotation class MissingAuthenticatedSessionProblemResponse

@Target(FUNCTION, ANNOTATION_CLASS)
@Retention(RUNTIME)
@ProblemResponse(status = 400, description = "Invalid registration request")
@ProblemResponse(status = 409, description = "Email already exists")
annotation class RegisterProblemResponses
