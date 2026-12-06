package com.hiringapp.candidate.controller.openapi

import com.hiringapp.candidate.controller.response.profile.CandidateProfileResponse
import com.hiringapp.shared.web.openapi.annotation.ProblemResponse
import com.hiringapp.shared.web.openapi.annotation.SuccessResponse
import kotlin.annotation.AnnotationRetention.RUNTIME
import kotlin.annotation.AnnotationTarget.ANNOTATION_CLASS
import kotlin.annotation.AnnotationTarget.FUNCTION

@Target(FUNCTION, ANNOTATION_CLASS)
@Retention(RUNTIME)
@SuccessResponse(
    description = "Current authenticated candidate profile",
    implementation = CandidateProfileResponse::class,
)
annotation class CurrentCandidateProfileSuccessResponse

@Target(FUNCTION, ANNOTATION_CLASS)
@Retention(RUNTIME)
@SuccessResponse(
    description = "Updated candidate profile",
    implementation = CandidateProfileResponse::class,
)
annotation class UpdatedCandidateProfileSuccessResponse

@Target(FUNCTION, ANNOTATION_CLASS)
@Retention(RUNTIME)
@ProblemResponse(status = 401, description = "No authenticated session")
@ProblemResponse(status = 403, description = "Authenticated user does not have the candidate role")
@ProblemResponse(status = 404, description = "Candidate profile was not found")
annotation class CandidateProfileReadProblemResponses

@Target(FUNCTION, ANNOTATION_CLASS)
@Retention(RUNTIME)
@ProblemResponse(status = 400, description = "Invalid candidate profile request")
@ProblemResponse(status = 401, description = "No authenticated session")
@ProblemResponse(status = 403, description = "Authenticated user does not have the candidate role")
@ProblemResponse(status = 404, description = "Candidate profile or referenced resource was not found")
annotation class CandidateProfileUpdateProblemResponses

@Target(FUNCTION, ANNOTATION_CLASS)
@Retention(RUNTIME)
@ProblemResponse(status = 401, description = "No authenticated session")
@ProblemResponse(status = 403, description = "Authenticated user does not have the candidate role")
@ProblemResponse(status = 404, description = "Candidate profile was not found")
annotation class CandidateProfileDeleteProblemResponses
