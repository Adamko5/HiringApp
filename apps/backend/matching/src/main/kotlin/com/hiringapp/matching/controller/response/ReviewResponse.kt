package com.hiringapp.matching.controller.response

import java.time.Instant
import java.util.UUID

data class ReviewResponse(
    val id: UUID,
    val companyId: UUID,
    val jobId: UUID,
    val candidateUserId: UUID,
    val shortlisted: Boolean,
    val status: String,
    val assignedEmployerUserId: UUID?,
    val version: Long,
    val canChangeStatus: Boolean,
    val allowedNextStatuses: List<String>,
    val lastActivityAt: Instant,
    val createdAt: Instant,
)
