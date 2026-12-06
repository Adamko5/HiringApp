package com.hiringapp.matching.controller.request

import java.util.UUID

data class AssignReviewRequest(
    val assigneeEmployerUserId: UUID?,
    val expectedVersion: Long,
)