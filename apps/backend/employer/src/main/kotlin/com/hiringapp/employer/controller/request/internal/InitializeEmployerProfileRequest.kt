package com.hiringapp.employer.controller.request.internal

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import java.util.UUID

data class InitializeEmployerProfileRequest(
    @field:NotNull
    val userId: UUID,
    @field:NotBlank
    val displayName: String,
)
