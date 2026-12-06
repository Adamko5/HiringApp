package com.hiringapp.storage.controller.openapi

import com.hiringapp.shared.web.openapi.annotation.ProblemResponse
import com.hiringapp.shared.web.openapi.annotation.SuccessResponse
import com.hiringapp.storage.controller.response.FileResponse
import kotlin.annotation.AnnotationRetention.RUNTIME
import kotlin.annotation.AnnotationTarget.ANNOTATION_CLASS
import kotlin.annotation.AnnotationTarget.FUNCTION

@Target(FUNCTION, ANNOTATION_CLASS)
@Retention(RUNTIME)
@SuccessResponse(
    status = 201,
    description = "Uploaded file metadata",
    implementation = FileResponse::class,
)
annotation class FileUploadSuccessResponse

@Target(FUNCTION, ANNOTATION_CLASS)
@Retention(RUNTIME)
@SuccessResponse(
    description = "File metadata",
    implementation = FileResponse::class,
)
annotation class FileMetadataSuccessResponse

@Target(FUNCTION, ANNOTATION_CLASS)
@Retention(RUNTIME)
@ProblemResponse(status = 400, description = "Invalid upload request")
@ProblemResponse(status = 401, description = "No authenticated session")
@ProblemResponse(status = 502, description = "Object storage provider is unavailable")
annotation class FileUploadProblemResponses

@Target(FUNCTION, ANNOTATION_CLASS)
@Retention(RUNTIME)
@ProblemResponse(status = 401, description = "No authenticated session")
@ProblemResponse(status = 404, description = "File was not found for the current user")
annotation class FileMetadataProblemResponses

@Target(FUNCTION, ANNOTATION_CLASS)
@Retention(RUNTIME)
@ProblemResponse(status = 401, description = "No authenticated session")
@ProblemResponse(status = 404, description = "File was not found for the current user")
@ProblemResponse(status = 502, description = "Object storage provider is unavailable")
annotation class FileDownloadProblemResponses
