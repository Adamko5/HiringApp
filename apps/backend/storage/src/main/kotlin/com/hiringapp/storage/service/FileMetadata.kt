package com.hiringapp.storage.service

import java.time.Instant
import java.util.UUID

data class FileMetadata(
    val id: UUID,
    val userId: UUID,
    val filename: String,
    val contentType: String,
    val size: Long,
    val storageKey: String,
    val createdAt: Instant,
)
