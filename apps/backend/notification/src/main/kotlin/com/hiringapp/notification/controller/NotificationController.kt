package com.hiringapp.notification.controller

import com.hiringapp.notification.controller.mapper.NotificationHttpMapper
import com.hiringapp.notification.controller.response.NotificationResponse
import com.hiringapp.notification.service.NotificationService
import com.hiringapp.shared.auth.AuthenticatedUserPrincipal
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.context.annotation.Lazy
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Sort
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PatchMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import java.util.UUID

@RestController
@RequestMapping("/api/notifications")
@Tag(name = "Notifications", description = "User notification management")
class NotificationController(
    @param:Lazy
    private val notificationService: NotificationService,
    private val notificationHttpMapper: NotificationHttpMapper,
) {
    @GetMapping
    @Operation(summary = "List notifications for the authenticated user")
    fun listNotifications(
        @AuthenticationPrincipal principal: AuthenticatedUserPrincipal,
        @RequestParam(defaultValue = "false") unreadOnly: Boolean,
        @RequestParam(defaultValue = "0") page: Int,
        @RequestParam(defaultValue = "20") size: Int,
    ): Page<NotificationResponse> {
        val pageable = PageRequest.of(page.coerceAtLeast(0), size.coerceIn(1, 100), Sort.by("createdAt").descending())
        return notificationService
            .listNotifications(principal.userId, unreadOnly, pageable)
            .map(notificationHttpMapper::toResponse)
    }

    @GetMapping("/unread-count")
    @Operation(summary = "Get unread notification count")
    fun getUnreadCount(
        @AuthenticationPrincipal principal: AuthenticatedUserPrincipal,
    ): Map<String, Long> = mapOf("count" to notificationService.getUnreadCount(principal.userId))

    @GetMapping("/{id}")
    @Operation(summary = "Get a single notification by ID")
    fun getNotification(
        @AuthenticationPrincipal principal: AuthenticatedUserPrincipal,
        @PathVariable id: UUID,
    ): ResponseEntity<NotificationResponse> {
        val notification =
            notificationService.findById(principal.userId, id)
                ?: return ResponseEntity.notFound().build()
        return ResponseEntity.ok(notificationHttpMapper.toResponse(notification))
    }

    @PatchMapping("/{id}/read")
    @Operation(summary = "Mark a notification as read")
    fun markAsRead(
        @AuthenticationPrincipal principal: AuthenticatedUserPrincipal,
        @PathVariable id: UUID,
    ): ResponseEntity<Unit> {
        val updated = notificationService.markAsRead(principal.userId, id)
        return if (updated) ResponseEntity.ok().build() else ResponseEntity.notFound().build()
    }

    @PatchMapping("/read-all")
    @Operation(summary = "Mark all notifications as read")
    fun markAllAsRead(
        @AuthenticationPrincipal principal: AuthenticatedUserPrincipal,
    ): ResponseEntity<Map<String, Int>> {
        val count = notificationService.markAllAsRead(principal.userId)
        return ResponseEntity.ok(mapOf("updated" to count))
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a notification")
    fun deleteNotification(
        @AuthenticationPrincipal principal: AuthenticatedUserPrincipal,
        @PathVariable id: UUID,
    ): ResponseEntity<Unit> {
        val deleted = notificationService.delete(principal.userId, id)
        return if (deleted) ResponseEntity.noContent().build() else ResponseEntity.notFound().build()
    }
}
