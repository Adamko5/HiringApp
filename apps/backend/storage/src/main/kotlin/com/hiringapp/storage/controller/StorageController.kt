package com.hiringapp.storage.controller

import com.hiringapp.shared.auth.AuthenticatedUserPrincipal
import com.hiringapp.shared.web.openapi.HiringAppOpenApiFactory
import com.hiringapp.storage.controller.openapi.FileDownloadProblemResponses
import com.hiringapp.storage.controller.openapi.FileMetadataProblemResponses
import com.hiringapp.storage.controller.openapi.FileMetadataSuccessResponse
import com.hiringapp.storage.controller.openapi.FileUploadProblemResponses
import com.hiringapp.storage.controller.openapi.FileUploadSuccessResponse
import com.hiringapp.storage.controller.response.FileResponse
import com.hiringapp.storage.mapper.FileHttpMapper
import com.hiringapp.storage.service.StorageService
import com.hiringapp.storage.service.UploadFileCommand
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import io.swagger.v3.oas.annotations.tags.Tag
import org.slf4j.LoggerFactory
import org.springframework.context.annotation.Lazy
import org.springframework.core.io.InputStreamResource
import org.springframework.http.ContentDisposition
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestPart
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.multipart.MultipartFile
import java.nio.charset.StandardCharsets
import java.util.UUID

@RestController
@RequestMapping("/api/storage")
@Tag(name = "Storage", description = "Private file upload, metadata, and download endpoints.")
class StorageController(
    @param:Lazy
    private val storageService: StorageService,
    private val fileHttpMapper: FileHttpMapper,
) {
    private val log = LoggerFactory.getLogger(javaClass)

    @PostMapping(
        "/upload",
        consumes = [MediaType.MULTIPART_FORM_DATA_VALUE],
    )
    @Operation(
        summary = "Upload a private file",
        description = "Stores a private file for the current authenticated user and returns file metadata.",
        security = [SecurityRequirement(name = HiringAppOpenApiFactory.SESSION_COOKIE_SECURITY_SCHEME)],
    )
    @FileUploadSuccessResponse
    @FileUploadProblemResponses
    @ResponseStatus(HttpStatus.CREATED)
    fun upload(
        @AuthenticationPrincipal
        principal: AuthenticatedUserPrincipal,
        @RequestPart("file")
        file: MultipartFile,
    ): FileResponse {
        log.info(
            "file_upload_received userId={} contentType={} size={}",
            principal.userId,
            file.contentType,
            file.size,
        )

        val response =
            storageService
                .upload(
                UploadFileCommand(
                    userId = principal.userId,
                    filename = file.originalFilename?.takeIf(String::isNotBlank) ?: file.name,
                    contentType = file.contentType?.takeIf(String::isNotBlank) ?: MediaType.APPLICATION_OCTET_STREAM_VALUE,
                    size = file.size,
                    inputStream = file.inputStream,
                ),
            ).let(fileHttpMapper::toResponse)

        log.info(
            "file_upload_completed userId={} fileId={} contentType={} size={}",
            principal.userId,
            response.id,
            response.contentType,
            response.size,
        )

        return response
    }

    @GetMapping("/files/{id}")
    @Operation(
        summary = "Get private file metadata",
        description = "Returns metadata for a file owned by the current authenticated user.",
        security = [SecurityRequirement(name = HiringAppOpenApiFactory.SESSION_COOKIE_SECURITY_SCHEME)],
    )
    @FileMetadataSuccessResponse
    @FileMetadataProblemResponses
    fun fileMetadata(
        @AuthenticationPrincipal
        principal: AuthenticatedUserPrincipal,
        @PathVariable
        id: UUID,
    ): FileResponse =
        storageService
            .readMetadata(id, principal.userId)
            .let(fileHttpMapper::toResponse)

    @GetMapping("/files/{id}/download")
    @Operation(
        summary = "Download a private file",
        description = "Streams a file owned by the current authenticated user through the backend.",
        security = [SecurityRequirement(name = HiringAppOpenApiFactory.SESSION_COOKIE_SECURITY_SCHEME)],
    )
    @FileDownloadProblemResponses
    fun download(
        @AuthenticationPrincipal
        principal: AuthenticatedUserPrincipal,
        @PathVariable
        id: UUID,
    ): ResponseEntity<InputStreamResource> {
        val download = storageService.download(id, principal.userId)
        val metadata = download.metadata
        val contentDisposition =
            ContentDisposition
                .attachment()
                .filename(metadata.filename, StandardCharsets.UTF_8)
                .build()

        return ResponseEntity
            .ok()
            .contentType(MediaType.parseMediaType(metadata.contentType))
            .contentLength(metadata.size)
            .header(HttpHeaders.CONTENT_DISPOSITION, contentDisposition.toString())
            .body(InputStreamResource(download.inputStream))
    }
}
