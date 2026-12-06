package com.hiringapp.employer.controller.openapi

import com.hiringapp.employer.controller.response.profile.EmployerProfileResponse
import com.hiringapp.shared.web.openapi.annotation.ProblemResponse
import com.hiringapp.shared.web.openapi.annotation.SuccessResponse
import kotlin.annotation.AnnotationRetention.RUNTIME
import kotlin.annotation.AnnotationTarget.ANNOTATION_CLASS
import kotlin.annotation.AnnotationTarget.FUNCTION

@Target(FUNCTION, ANNOTATION_CLASS)
@Retention(RUNTIME)
@SuccessResponse(
    description = "Current authenticated employer profile",
    implementation = EmployerProfileResponse::class,
)
annotation class CurrentEmployerProfileSuccessResponse

@Target(FUNCTION, ANNOTATION_CLASS)
@Retention(RUNTIME)
@SuccessResponse(
    description = "Updated employer profile",
    implementation = EmployerProfileResponse::class,
)
annotation class UpdatedEmployerProfileSuccessResponse

@Target(FUNCTION, ANNOTATION_CLASS)
@Retention(RUNTIME)
@ProblemResponse(status = 401, description = "No authenticated session")
@ProblemResponse(status = 403, description = "Authenticated user does not have the employer role")
@ProblemResponse(status = 404, description = "Employer profile was not found")
annotation class EmployerProfileReadProblemResponses

@Target(FUNCTION, ANNOTATION_CLASS)
@Retention(RUNTIME)
@ProblemResponse(status = 400, description = "Invalid employer profile request")
@ProblemResponse(status = 401, description = "No authenticated session")
@ProblemResponse(status = 403, description = "Authenticated user does not have the employer role")
@ProblemResponse(status = 404, description = "Employer profile was not found")
annotation class EmployerProfileUpdateProblemResponses

@Target(FUNCTION, ANNOTATION_CLASS)
@Retention(RUNTIME)
@ProblemResponse(status = 401, description = "No authenticated session")
@ProblemResponse(status = 403, description = "Authenticated user does not have the employer role")
@ProblemResponse(status = 404, description = "Employer profile was not found")
annotation class EmployerProfileDeleteProblemResponses
