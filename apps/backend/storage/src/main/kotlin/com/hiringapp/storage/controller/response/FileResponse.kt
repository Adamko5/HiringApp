package com.hiringapp.storage.controller.response

import java.time.Instant
import java.util.UUID

data class FileResponse(
    val id: UUID,
    val filename: String,
    val contentType: String,
    val size: Long,
    val createdAt: Instant,
)
