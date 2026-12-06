package com.hiringapp.employer.controller.request.company

import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

data class InviteEmployerRequest(
    @field:NotBlank
    @field:Email
    @field:Size(max = 320)
    val email: String,
)
