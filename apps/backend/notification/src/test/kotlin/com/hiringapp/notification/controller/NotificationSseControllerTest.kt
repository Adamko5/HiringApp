package com.hiringapp.notification.controller

import com.hiringapp.notification.service.NotificationService
import com.hiringapp.notification.sse.SseConnectionRegistry
import com.hiringapp.shared.auth.AuthenticatedUserPrincipal
import com.hiringapp.shared.auth.RoleCode
import com.hiringapp.shared.auth.UserAccountStatus
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.Mock
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.any
import org.mockito.kotlin.eq
import org.mockito.kotlin.verify
import java.util.UUID

@ExtendWith(MockitoExtension::class)
class NotificationSseControllerTest {
    @Mock
    private lateinit var sseConnectionRegistry: SseConnectionRegistry

    @Mock
    private lateinit var notificationService: NotificationService

    @Test
    fun `streamNotifications registers emitter and publishes initial unread count`() {
        val userId = UUID.fromString("00000000-0000-0000-0000-000000000001")
        val controller = NotificationSseController(sseConnectionRegistry, notificationService)
        val principal =
            AuthenticatedUserPrincipal(
                userId = userId,
                email = "user@example.com",
                displayName = "User",
                roles = setOf(RoleCode.EMPLOYER),
                status = UserAccountStatus.ACTIVE,
            )

        controller.streamNotifications(principal)

        verify(sseConnectionRegistry).register(eq(userId), any())
        verify(notificationService).publishInitialUnreadCount(userId)
    }
}
