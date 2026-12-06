package com.hiringapp.employer.controller.response.company

import java.time.Instant
import java.util.UUID

data class InviteResponse(
    val inviteId: UUID,
    val companyId: UUID,
    val invitedEmail: String,
    val inviteToken: String,
    val status: String,
    val invitedByUserId: UUID,
    val expiresAt: Instant,
    val createdAt: Instant,
)
