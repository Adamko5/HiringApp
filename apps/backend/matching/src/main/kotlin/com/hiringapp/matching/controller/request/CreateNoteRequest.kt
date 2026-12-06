package com.hiringapp.matching.controller.request

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size
import java.util.UUID

data class CreateNoteRequest(
    @field:NotBlank
    @field:Size(max = 3000)
    val body: String,
    val clientRequestId: UUID? = null,
)