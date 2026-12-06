package com.hiringapp.notification.controller

import com.hiringapp.notification.service.NotificationService
import com.hiringapp.notification.sse.SseConnectionRegistry
import com.hiringapp.shared.auth.AuthenticatedUserPrincipal
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.context.annotation.Lazy
import org.springframework.http.MediaType
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter

@RestController
@RequestMapping("/api/notifications")
@Tag(name = "Notifications SSE", description = "Server-Sent Events for real-time notification updates")
class NotificationSseController(
    @param:Lazy
    private val sseConnectionRegistry: SseConnectionRegistry,
    @param:Lazy
    private val notificationService: NotificationService,
) {
    @GetMapping("/stream", produces = [MediaType.TEXT_EVENT_STREAM_VALUE])
    @Operation(summary = "Subscribe to real-time notification events via SSE")
    fun streamNotifications(
        @AuthenticationPrincipal principal: AuthenticatedUserPrincipal,
    ): SseEmitter {
        val emitter = SseEmitter(300_000L)
        sseConnectionRegistry.register(principal.userId, emitter)
        notificationService.publishInitialUnreadCount(principal.userId)
        return emitter
    }
}
