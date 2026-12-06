package com.hiringapp.email.controller

import com.hiringapp.email.persistence.model.EmailCategory
import com.hiringapp.email.service.EmailOutboxService
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.util.UUID

@RestController
@RequestMapping("/api/internal/email")
@Tag(name = "Internal Email", description = "Internal API for sending emails from other services")
class InternalEmailController(
    private val emailOutboxService: EmailOutboxService,
) {
    data class SendEmailRequest(
        @field:Email @field:NotBlank val to: String,
        val toUserId: UUID? = null,
        @field:NotBlank val templateName: String,
        val templateVariables: Map<String, Any> = emptyMap(),
        val dedupeKey: String? = null,
        val category: EmailCategory = EmailCategory.TRANSACTIONAL,
    )

    @PostMapping("/send")
    @Operation(summary = "Enqueue an email for delivery (internal service-to-service)")
    fun sendEmail(
        @Valid @RequestBody request: SendEmailRequest,
    ): ResponseEntity<Map<String, Any>> {
        val outbox = emailOutboxService.enqueue(
            EmailOutboxService.EmailRequest(
                to = request.to,
                toUserId = request.toUserId,
                templateName = request.templateName,
                templateVariables = request.templateVariables,
                dedupeKey = request.dedupeKey,
                category = request.category,
            )
        )
        return ResponseEntity.status(HttpStatus.CREATED).body(
            mapOf(
                "id" to outbox.id.toString(),
                "status" to outbox.status.name,
                "to" to outbox.toEmail,
            )
        )
    }
}