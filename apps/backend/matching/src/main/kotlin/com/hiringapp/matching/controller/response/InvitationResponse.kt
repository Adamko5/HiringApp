package com.hiringapp.matching.controller.response

import java.time.Instant
import java.util.UUID

data class InvitationResponse(
    val id: UUID,
    val reviewId: UUID,
    val jobId: UUID,
    val candidateUserId: UUID,
    val employerUserId: UUID,
    val message: String?,
    val status: String,
    val version: Long,
    val createdAt: Instant,
)