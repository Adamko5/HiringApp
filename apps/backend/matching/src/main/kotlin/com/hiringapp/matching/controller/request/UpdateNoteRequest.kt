package com.hiringapp.matching.controller.request

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

data class UpdateNoteRequest(
    @field:NotBlank
    @field:Size(max = 3000)
    val body: String,
    val expectedVersion: Long,
)