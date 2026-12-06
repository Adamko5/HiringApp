package com.hiringapp.notification.controller.response

import java.time.Instant
import java.util.UUID

data class NotificationPreferenceResponse(
    val userId: UUID,
    val notificationType: String,
    val channel: String,
    val enabled: Boolean,
    val defaultEnabled: Boolean,
    val mandatory: Boolean,
    val updatedAt: Instant?,
)
