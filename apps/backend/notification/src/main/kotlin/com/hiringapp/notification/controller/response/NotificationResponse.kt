package com.hiringapp.notification.controller.response

import java.time.Instant
import java.util.UUID

data class NotificationResponse(
    val id: UUID,
    val recipientUserId: UUID,
    val type: String,
    val title: String,
    val body: String?,
    val payload: String,
    val dedupeKey: String?,
    val readAt: Instant?,
    val createdAt: Instant,
)
