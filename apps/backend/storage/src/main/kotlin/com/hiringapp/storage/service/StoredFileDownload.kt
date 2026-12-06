package com.hiringapp.storage.service

import java.io.InputStream

data class StoredFileDownload(
    val metadata: FileMetadata,
    val inputStream: InputStream,
)
