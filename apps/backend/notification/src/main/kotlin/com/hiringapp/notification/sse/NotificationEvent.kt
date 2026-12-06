package com.hiringapp.notification.sse

import com.hiringapp.notification.persistence.model.NotificationDbo

sealed interface NotificationEvent {
    data class NewNotification(
        val notification: NotificationDbo,
    ) : NotificationEvent

    data class UnreadCountChanged(
        val count: Long,
    ) : NotificationEvent

    data object Heartbeat : NotificationEvent
}
