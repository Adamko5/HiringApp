package com.hiringapp.storage.controller

import com.hiringapp.shared.web.problem.SharedRestExceptionHandler
import com.hiringapp.storage.exception.FileNotFoundException
import com.hiringapp.storage.exception.FileStorageException
import com.hiringapp.storage.exception.InvalidFileUploadException
import org.slf4j.LoggerFactory
import org.springframework.http.HttpStatus
import org.springframework.http.ProblemDetail
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.web.multipart.MaxUploadSizeExceededException

@RestControllerAdvice(assignableTypes = [StorageController::class])
class StorageExceptionHandler : SharedRestExceptionHandler() {
    private val log = LoggerFactory.getLogger(javaClass)

    @ExceptionHandler(FileNotFoundException::class)
    fun handleFileNotFound(exception: FileNotFoundException): ProblemDetail =
        problemDetail(
            status = HttpStatus.NOT_FOUND,
            title = "File not found",
            detail = exception.message ?: "File was not found.",
        )

    @ExceptionHandler(InvalidFileUploadException::class, MaxUploadSizeExceededException::class)
    fun handleInvalidUpload(exception: Exception): ProblemDetail {
        log.warn("invalid_file_upload detail={}", exception.message)

        return problemDetail(
            status = HttpStatus.BAD_REQUEST,
            title = "Invalid file upload",
            detail = exception.message ?: "The uploaded file is invalid.",
        )
    }

    @ExceptionHandler(FileStorageException::class)
    fun handleStorageUnavailable(exception: FileStorageException): ProblemDetail {
        log.error("file_storage_unavailable detail={}", exception.message, exception)

        return problemDetail(
            status = HttpStatus.BAD_GATEWAY,
            title = "Storage provider unavailable",
            detail = exception.message ?: "Object storage is currently unavailable.",
        )
    }
}
