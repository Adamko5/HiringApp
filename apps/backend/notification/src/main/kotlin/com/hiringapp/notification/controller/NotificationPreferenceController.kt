package com.hiringapp.notification.controller

import com.hiringapp.notification.controller.mapper.NotificationHttpMapper
import com.hiringapp.notification.controller.response.NotificationPreferenceResponse
import com.hiringapp.notification.service.NotificationService
import com.hiringapp.shared.auth.AuthenticatedUserPrincipal
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import jakarta.validation.constraints.NotBlank
import org.springframework.context.annotation.Lazy
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/notifications/preferences")
@Tag(name = "Notification Preferences", description = "User notification preferences management")
class NotificationPreferenceController(
    @param:Lazy
    private val notificationService: NotificationService,
    private val notificationHttpMapper: NotificationHttpMapper,
) {
    data class UpsertPreferenceRequest(
        @field:NotBlank val notificationType: String,
        @field:NotBlank val channel: String,
        val enabled: Boolean,
    )

    @GetMapping
    @Operation(summary = "Get notification preferences for the authenticated user")
    fun getPreferences(
        @AuthenticationPrincipal principal: AuthenticatedUserPrincipal,
    ): List<NotificationPreferenceResponse> =
        notificationService
            .getPreferences(principal.userId)
            .map(notificationHttpMapper::toPreferenceResponse)

    @PutMapping
    @Operation(summary = "Upsert a notification preference")
    fun upsertPreference(
        @AuthenticationPrincipal principal: AuthenticatedUserPrincipal,
        @Valid @RequestBody request: UpsertPreferenceRequest,
    ): ResponseEntity<NotificationPreferenceResponse> {
        val preference =
            notificationService.upsertPreference(
                userId = principal.userId,
                notificationType = request.notificationType,
                channel = request.channel,
                enabled = request.enabled,
            )
        return ResponseEntity.ok(notificationHttpMapper.toPreferenceResponse(preference))
    }
}
