package com.hiringapp.notification.service

import com.fasterxml.jackson.databind.ObjectMapper
import com.hiringapp.notification.exception.NotificationValidationException
import com.hiringapp.notification.persistence.model.NotificationChannel
import com.hiringapp.notification.persistence.model.NotificationDbo
import com.hiringapp.notification.persistence.model.NotificationPreferenceDbo
import com.hiringapp.notification.persistence.model.NotificationPreferenceId
import com.hiringapp.notification.persistence.repository.NotificationPreferenceRepository
import com.hiringapp.notification.persistence.repository.NotificationRepository
import com.hiringapp.notification.sse.NotificationEvent
import com.hiringapp.notification.sse.SseConnectionRegistry
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.Mock
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.any
import org.mockito.kotlin.argumentCaptor
import org.mockito.kotlin.eq
import org.mockito.kotlin.never
import org.mockito.kotlin.times
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.Pageable
import java.util.Optional
import java.util.UUID

@ExtendWith(MockitoExtension::class)
class NotificationServiceTest {
    @Mock
    private lateinit var notificationRepository: NotificationRepository

    @Mock
    private lateinit var preferenceRepository: NotificationPreferenceRepository

    @Mock
    private lateinit var sseConnectionRegistry: SseConnectionRegistry

    @Mock
    private lateinit var emailInternalClient: EmailInternalClient

    private lateinit var service: NotificationService

    private val userId = UUID.fromString("00000000-0000-0000-0000-000000000001")
    private val notificationId = UUID.fromString("00000000-0000-0000-0000-000000000010")

    @BeforeEach
    fun setUp() {
        service = NotificationService(notificationRepository, preferenceRepository, sseConnectionRegistry, ObjectMapper(), emailInternalClient)
    }

    @Test
    fun `listNotifications delegates to repository`() {
        val pageable: Pageable = Pageable.ofSize(20)
        val expected = PageImpl<NotificationDbo>(emptyList())
        whenever(notificationRepository.findByRecipientUserIdOrderByCreatedAtDesc(eq(userId), any())).thenReturn(expected)

        val result = service.listNotifications(userId, pageable = pageable)

        assertEquals(expected, result)
    }

    @Test
    fun `listNotifications with unreadOnly delegates to unread query`() {
        val pageable: Pageable = Pageable.ofSize(20)
        val expected = PageImpl<NotificationDbo>(emptyList())
        whenever(notificationRepository.findUnreadByRecipientUserId(eq(userId), any())).thenReturn(expected)

        val result = service.listNotifications(userId, unreadOnly = true, pageable = pageable)

        assertEquals(expected, result)
    }

    @Test
    fun `getUnreadCount returns count from repository`() {
        whenever(notificationRepository.countUnreadByRecipientUserId(userId)).thenReturn(5L)

        assertEquals(5L, service.getUnreadCount(userId))
    }

    @Test
    fun `findById returns notification when found`() {
        val notification = NotificationDbo(recipientUserId = userId, type = "COMPANY_INVITE_ACCEPTED", title = "COMPANY_INVITE_ACCEPTED")
        whenever(notificationRepository.findByRecipientUserIdAndId(userId, notificationId)).thenReturn(notification)

        val result = service.findById(userId, notificationId)

        assertNotNull(result)
        assertEquals(notification, result)
    }

    @Test
    fun `findById returns null when not found`() {
        whenever(notificationRepository.findByRecipientUserIdAndId(userId, notificationId)).thenReturn(null)

        assertNull(service.findById(userId, notificationId))
    }

    @Test
    fun `markAsRead updates and publishes unread count`() {
        whenever(notificationRepository.markOneAsRead(eq(userId), eq(notificationId), any())).thenReturn(1)
        whenever(notificationRepository.countUnreadByRecipientUserId(userId)).thenReturn(0L)

        val result = service.markAsRead(userId, notificationId)

        assertTrue(result)
        val event = argumentCaptor<NotificationEvent>()
        verify(sseConnectionRegistry).publish(eq(userId), event.capture())
        assertEquals(NotificationEvent.UnreadCountChanged(0L), event.firstValue)
    }

    @Test
    fun `markAsRead returns false when no rows updated`() {
        whenever(notificationRepository.markOneAsRead(eq(userId), eq(notificationId), any())).thenReturn(0)

        val result = service.markAsRead(userId, notificationId)

        assertTrue(!result)
        verify(sseConnectionRegistry, never()).publish(any(), any<NotificationEvent>())
    }

    @Test
    fun `markAllAsRead updates and publishes zero count`() {
        whenever(notificationRepository.markAllAsRead(eq(userId), any())).thenReturn(3)

        val result = service.markAllAsRead(userId)

        assertEquals(3, result)
        val event = argumentCaptor<NotificationEvent>()
        verify(sseConnectionRegistry).publish(eq(userId), event.capture())
        assertEquals(NotificationEvent.UnreadCountChanged(0L), event.firstValue)
    }

    @Test
    fun `markAllAsRead does not publish when zero rows updated`() {
        whenever(notificationRepository.markAllAsRead(eq(userId), any())).thenReturn(0)

        val result = service.markAllAsRead(userId)

        assertEquals(0, result)
        verify(sseConnectionRegistry, never()).publish(any(), any<NotificationEvent>())
    }

    @Test
    fun `delete removes notification and publishes count`() {
        val notification = NotificationDbo(recipientUserId = userId, type = "COMPANY_INVITE_ACCEPTED", title = "COMPANY_INVITE_ACCEPTED")
        whenever(notificationRepository.findByRecipientUserIdAndId(userId, notificationId)).thenReturn(notification)
        whenever(notificationRepository.countUnreadByRecipientUserId(userId)).thenReturn(2L)

        val result = service.delete(userId, notificationId)

        assertTrue(result)
        verify(notificationRepository).delete(notification)
        val event = argumentCaptor<NotificationEvent>()
        verify(sseConnectionRegistry).publish(eq(userId), event.capture())
        assertEquals(NotificationEvent.UnreadCountChanged(2L), event.firstValue)
    }

    @Test
    fun `delete returns false when notification not found`() {
        whenever(notificationRepository.findByRecipientUserIdAndId(userId, notificationId)).thenReturn(null)

        val result = service.delete(userId, notificationId)

        assertTrue(!result)
        verify(notificationRepository, never()).delete(any())
    }

    @Test
    fun `createNotification creates and publishes events when preference allows`() {
        val request =
            NotificationService.CreateNotificationRequest(
                recipientUserId = userId,
                type = "COMPANY_INVITE_ACCEPTED",
                title = "Test Notification",
                body = "Hello",
            )
        whenever(
            preferenceRepository.findById(
                NotificationPreferenceId(userId, "COMPANY_INVITE_ACCEPTED", NotificationChannel.IN_APP.channel),
            ),
        ).thenReturn(Optional.empty())
        val saved = NotificationDbo(recipientUserId = userId, type = "COMPANY_INVITE_ACCEPTED", title = "Test Notification", body = "Hello")
        whenever(notificationRepository.save(any<NotificationDbo>())).thenReturn(saved)
        whenever(notificationRepository.countUnreadByRecipientUserId(userId)).thenReturn(1L)

        val result = service.createNotification(request)

        assertNotNull(result)
        assertEquals("Test Notification", result!!.title)
        val event = argumentCaptor<NotificationEvent>()
        verify(sseConnectionRegistry, times(2)).publish(eq(userId), event.capture())
        assertTrue(event.allValues.any { it == NotificationEvent.NewNotification(saved) })
        assertTrue(event.allValues.any { it == NotificationEvent.UnreadCountChanged(1L) })
    }

    @Test
    fun `createNotification returns null when preference is disabled`() {
        val request =
            NotificationService.CreateNotificationRequest(
                recipientUserId = userId,
                type = "COMPANY_INVITE_ACCEPTED",
                title = "COMPANY_INVITE_ACCEPTED",
            )
        val pref = NotificationPreferenceDbo(userId, "COMPANY_INVITE_ACCEPTED", NotificationChannel.IN_APP.channel, enabled = false)
        whenever(
            preferenceRepository.findById(
                NotificationPreferenceId(userId, "COMPANY_INVITE_ACCEPTED", NotificationChannel.IN_APP.channel),
            ),
        ).thenReturn(Optional.of(pref))

        val result = service.createNotification(request)

        assertNull(result)
        verify(notificationRepository, never()).save(any())
    }

    @Test
    fun `createNotification ignores disabled preference for mandatory type`() {
        val request =
            NotificationService.CreateNotificationRequest(
                recipientUserId = userId,
                type = "APPLICATION_STATUS_CHANGE",
                title = "Application status changed",
            )
        val pref = NotificationPreferenceDbo(userId, "APPLICATION_STATUS_CHANGE", NotificationChannel.IN_APP.channel, enabled = false)
        whenever(
            preferenceRepository.findById(
                NotificationPreferenceId(userId, "APPLICATION_STATUS_CHANGE", NotificationChannel.IN_APP.channel),
            ),
        ).thenReturn(Optional.of(pref))
        val saved = NotificationDbo(recipientUserId = userId, type = "APPLICATION_STATUS_CHANGE", title = "Application status changed")
        whenever(notificationRepository.save(any<NotificationDbo>())).thenReturn(saved)
        whenever(notificationRepository.countUnreadByRecipientUserId(userId)).thenReturn(1L)

        val result = service.createNotification(request)

        assertNotNull(result)
        verify(notificationRepository).save(any<NotificationDbo>())
    }

    @Test
    fun `createNotification returns null when dedupeKey matches existing`() {
        val request =
            NotificationService.CreateNotificationRequest(
                recipientUserId = userId,
                type = "COMPANY_INVITE_ACCEPTED",
                title = "COMPANY_INVITE_ACCEPTED",
                dedupeKey = "dupe-123",
            )
        whenever(notificationRepository.findByRecipientUserIdAndDedupeKey(userId, "dupe-123"))
            .thenReturn(NotificationDbo(recipientUserId = userId, type = "COMPANY_INVITE_ACCEPTED", title = "Existing"))

        val result = service.createNotification(request)

        assertNull(result)
        verify(notificationRepository, never()).save(any())
    }

    @Test
    fun `createNotification handles DataIntegrityViolationException with dedupeKey`() {
        val request =
            NotificationService.CreateNotificationRequest(
                recipientUserId = userId,
                type = "COMPANY_INVITE_ACCEPTED",
                title = "COMPANY_INVITE_ACCEPTED",
                dedupeKey = "dupe-123",
            )
        whenever(
            preferenceRepository.findById(
                NotificationPreferenceId(userId, "COMPANY_INVITE_ACCEPTED", NotificationChannel.IN_APP.channel),
            ),
        ).thenReturn(Optional.empty())
        whenever(notificationRepository.save(any<NotificationDbo>())).thenThrow(DataIntegrityViolationException("dup"))

        val result = service.createNotification(request)

        assertNull(result)
    }

    @Test
    fun `createNotification rejects unknown type`() {
        val request =
            NotificationService.CreateNotificationRequest(
                recipientUserId = userId,
                type = "UNKNOWN",
                title = "Test",
            )

        assertThrows(NotificationValidationException::class.java) {
            service.createNotification(request)
        }
        verify(notificationRepository, never()).save(any())
    }

    @Test
    fun `createNotification rejects invalid payload`() {
        val request =
            NotificationService.CreateNotificationRequest(
                recipientUserId = userId,
                type = "COMPANY_INVITE_ACCEPTED",
                title = "Test",
                payload = "not-json",
            )

        assertThrows(NotificationValidationException::class.java) {
            service.createNotification(request)
        }
        verify(notificationRepository, never()).save(any())
    }

    @Test
    fun `publishInitialUnreadCount publishes current unread count`() {
        whenever(notificationRepository.countUnreadByRecipientUserId(userId)).thenReturn(7L)

        service.publishInitialUnreadCount(userId)

        val event = argumentCaptor<NotificationEvent>()
        verify(sseConnectionRegistry).publish(eq(userId), event.capture())
        assertEquals(NotificationEvent.UnreadCountChanged(7L), event.firstValue)
    }

    @Test
    fun `getPreferences returns defaults with explicit overrides`() {
        val prefs = listOf(NotificationPreferenceDbo(userId, "COMPANY_INVITE_ACCEPTED", "IN_APP", enabled = false))
        whenever(preferenceRepository.findByUserId(userId)).thenReturn(prefs)

        val result = service.getPreferences(userId)

        assertEquals(16, result.size)
        assertEquals(
            false,
            result.first {
                it.notificationType == "COMPANY_INVITE_ACCEPTED" && it.channel == NotificationChannel.IN_APP.channel
            }.enabled,
        )
        assertTrue(
            result
                .filterNot {
                    it.notificationType == "COMPANY_INVITE_ACCEPTED" && it.channel == NotificationChannel.IN_APP.channel
                }.all { it.enabled },
        )
        assertTrue(result.first { it.notificationType == "APPLICATION_STATUS_CHANGE" }.mandatory)
    }

    @Test
    fun `upsertPreference saves and returns preference`() {
        val pref = NotificationPreferenceDbo(userId, "COMPANY_INVITE_ACCEPTED", "IN_APP", enabled = true)
        whenever(preferenceRepository.save(any<NotificationPreferenceDbo>())).thenReturn(pref)

        val result = service.upsertPreference(userId, "COMPANY_INVITE_ACCEPTED", "IN_APP", true)

        assertEquals(pref.notificationType, result.notificationType)
        assertEquals(pref.channel, result.channel)
        assertEquals(pref.enabled, result.enabled)
        assertTrue(!result.mandatory)
        verify(preferenceRepository).save(any<NotificationPreferenceDbo>())
    }

    @Test
    fun `upsertPreference rejects unknown channel`() {
        assertThrows(NotificationValidationException::class.java) {
            service.upsertPreference(userId, "COMPANY_INVITE_ACCEPTED", "UNKNOWN", true)
        }
        verify(preferenceRepository, never()).save(any<NotificationPreferenceDbo>())
    }

    @Test
    fun `upsertPreference keeps mandatory types enabled`() {
        val pref = NotificationPreferenceDbo(userId, "APPLICATION_STATUS_CHANGE", "IN_APP", enabled = true)
        whenever(preferenceRepository.save(any<NotificationPreferenceDbo>())).thenReturn(pref)

        val result = service.upsertPreference(userId, "APPLICATION_STATUS_CHANGE", "IN_APP", false)

        assertTrue(result.enabled)
        verify(preferenceRepository).save(any<NotificationPreferenceDbo>())
    }
}
