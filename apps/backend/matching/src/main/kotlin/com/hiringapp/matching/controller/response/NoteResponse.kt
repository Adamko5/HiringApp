package com.hiringapp.matching.controller.response

import java.time.Instant
import java.util.UUID

data class NoteResponse(
    val id: UUID,
    val reviewId: UUID,
    val authorEmployerUserId: UUID,
    val updatedByEmployerUserId: UUID,
    val body: String,
    val visibility: String,
    val clientRequestId: UUID?,
    val version: Long,
    val createdAt: Instant,
    val updatedAt: Instant,
)