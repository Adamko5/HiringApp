package com.hiringapp.employer.controller.openapi.job

import com.hiringapp.employer.controller.response.job.JobDetailResponse
import com.hiringapp.employer.controller.response.job.JobWorkspaceResponse
import com.hiringapp.employer.controller.response.job.SkillSearchResponse
import com.hiringapp.shared.web.openapi.annotation.ProblemResponse
import com.hiringapp.shared.web.openapi.annotation.SuccessResponse
import kotlin.annotation.AnnotationRetention.RUNTIME
import kotlin.annotation.AnnotationTarget.ANNOTATION_CLASS
import kotlin.annotation.AnnotationTarget.FUNCTION

@Target(FUNCTION, ANNOTATION_CLASS)
@Retention(RUNTIME)
@SuccessResponse(
    description = "Employer job workspace overview",
    implementation = JobWorkspaceResponse::class,
)
annotation class JobWorkspaceSuccessResponse

@Target(FUNCTION, ANNOTATION_CLASS)
@Retention(RUNTIME)
@SuccessResponse(
    description = "Job details",
    implementation = JobDetailResponse::class,
)
annotation class JobDetailSuccessResponse

@Target(FUNCTION, ANNOTATION_CLASS)
@Retention(RUNTIME)
@SuccessResponse(
    description = "List of skills matching the search query",
    implementation = SkillSearchResponse::class,
)
annotation class SkillSearchSuccessResponse

@Target(FUNCTION, ANNOTATION_CLASS)
@Retention(RUNTIME)
@ProblemResponse(status = 400, description = "Invalid request data")
@ProblemResponse(status = 401, description = "No authenticated session")
@ProblemResponse(status = 403, description = "Authenticated user does not have the employer role or lacks access")
@ProblemResponse(status = 404, description = "Job or company not found")
annotation class EmployerJobReadProblemResponses

@Target(FUNCTION, ANNOTATION_CLASS)
@Retention(RUNTIME)
@ProblemResponse(status = 400, description = "Invalid request data")
@ProblemResponse(status = 401, description = "No authenticated session")
@ProblemResponse(status = 403, description = "Authenticated user does not have the employer role or lacks access")
@ProblemResponse(status = 404, description = "Job or company not found")
@ProblemResponse(status = 409, description = "Invalid status transition or publish blocked by company verification")
annotation class EmployerJobWriteProblemResponses
