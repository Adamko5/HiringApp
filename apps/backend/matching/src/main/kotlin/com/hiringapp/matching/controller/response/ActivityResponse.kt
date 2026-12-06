package com.hiringapp.matching.controller.response

import java.time.Instant
import java.util.UUID

data class ActivityResponse(
    val id: UUID,
    val reviewId: UUID,
    val actorType: String,
    val actorUserId: UUID?,
    val activityType: String,
    val payload: Map<String, String>,
    val occurredAt: Instant,
)