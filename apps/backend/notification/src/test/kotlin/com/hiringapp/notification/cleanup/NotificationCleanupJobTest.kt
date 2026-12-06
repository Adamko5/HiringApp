package com.hiringapp.notification.cleanup

import com.hiringapp.notification.persistence.repository.NotificationRepository
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.Mock
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.any
import org.mockito.kotlin.argumentCaptor
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import java.time.Instant

@ExtendWith(MockitoExtension::class)
class NotificationCleanupJobTest {
    @Mock
    private lateinit var notificationRepository: NotificationRepository

    @Test
    fun `cleanupOldNotifications deletes read and unread older than retention`() {
        whenever(notificationRepository.deleteReadOlderThan(any())).thenReturn(5)
        whenever(notificationRepository.deleteUnreadOlderThan(any())).thenReturn(2)

        val job = NotificationCleanupJob(notificationRepository, 90, 365)
        val before = Instant.now()
        job.cleanupOldNotifications()
        val after = Instant.now()

        val readCutoff = argumentCaptor<Instant>()
        val unreadCutoff = argumentCaptor<Instant>()
        verify(notificationRepository).deleteReadOlderThan(readCutoff.capture())
        verify(notificationRepository).deleteUnreadOlderThan(unreadCutoff.capture())
        assertTrue(readCutoff.firstValue in before.minusSeconds(90 * 86400L)..after.minusSeconds(90 * 86400L))
        assertTrue(unreadCutoff.firstValue in before.minusSeconds(365 * 86400L)..after.minusSeconds(365 * 86400L))
    }
}
