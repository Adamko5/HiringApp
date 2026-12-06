package com.hiringapp.employer.controller.request.company

import jakarta.validation.constraints.NotBlank

data class AcceptInviteRequest(
    @field:NotBlank
    val token: String,
)
