package com.hiringapp.storage.storage

import java.io.InputStream

interface ObjectStorageAdapter {
    fun putObject(
        storageKey: String,
        contentType: String,
        size: Long,
        inputStream: InputStream,
    )

    fun getObject(storageKey: String): InputStream
}
