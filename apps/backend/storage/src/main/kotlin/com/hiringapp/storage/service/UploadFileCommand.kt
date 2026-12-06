package com.hiringapp.storage.service

import java.io.InputStream
import java.util.UUID

data class UploadFileCommand(
    val userId: UUID,
    val filename: String,
    val contentType: String,
    val size: Long,
    val inputStream: InputStream,
)
