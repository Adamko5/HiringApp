package com.hiringapp.candidate.controller.request.internal

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import java.util.UUID

data class InitializeCandidateProfileRequest(
    @field:NotNull
    val userId: UUID,
    @field:NotBlank
    val displayName: String,
)
