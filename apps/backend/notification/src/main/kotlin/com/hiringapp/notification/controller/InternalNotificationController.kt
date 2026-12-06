package com.hiringapp.notification.controller

import com.hiringapp.notification.persistence.model.NotificationDbo
import com.hiringapp.notification.service.NotificationPreferenceService
import com.hiringapp.notification.service.NotificationService
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import org.springframework.context.annotation.Lazy
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.util.UUID

@RestController
@RequestMapping("/api/internal/notification")
@Tag(name = "Internal Notifications", description = "Internal API for creating notifications from other services")
class InternalNotificationController(
    @param:Lazy
    private val notificationService: NotificationService,
    private val notificationPreferenceService: NotificationPreferenceService,
) {
    data class CreateNotificationRequest(
        @field:NotNull val recipientUserId: UUID,
        @field:NotBlank val type: String,
        @field:NotBlank val title: String,
        val body: String? = null,
        val payload: String = "{}",
        val dedupeKey: String? = null,
        val recipientEmail: String? = null,
    )

    @PostMapping("/notifications")
    @Operation(summary = "Create a notification (internal service-to-service)")
    fun createNotification(
        @Valid @RequestBody request: CreateNotificationRequest,
    ): ResponseEntity<NotificationDbo> {
        val notification =
            notificationService.createNotification(
                NotificationService.CreateNotificationRequest(
                    recipientUserId = request.recipientUserId,
                    type = request.type,
                    title = request.title,
                    body = request.body,
                    payload = request.payload,
                    dedupeKey = request.dedupeKey,
                    recipientEmail = request.recipientEmail,
                ),
            )

        return if (notification != null) {
            ResponseEntity.status(HttpStatus.CREATED).body(notification)
        } else {
            ResponseEntity.status(HttpStatus.NO_CONTENT).build()
        }
    }

    @PostMapping("/preferences/{userId}/unsubscribe-email")
    @Operation(summary = "Disable all EMAIL notification preferences for a user (one-click unsubscribe)")
    fun unsubscribeEmail(
        @PathVariable userId: UUID,
    ): ResponseEntity<Map<String, Any>> {
        val disabled = notificationPreferenceService.disableAllEmailPreferences(userId)
        return ResponseEntity.ok(
            mapOf(
                "userId" to userId.toString(),
                "disabledEmailPreferences" to disabled,
            )
        )
    }
}
