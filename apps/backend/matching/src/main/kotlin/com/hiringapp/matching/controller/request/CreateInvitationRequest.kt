package com.hiringapp.matching.controller.request

import jakarta.validation.constraints.Size

data class CreateInvitationRequest(
    @field:Size(max = 1200)
    val message: String? = null,
)