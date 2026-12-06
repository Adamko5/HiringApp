package com.hiringapp.storage.exception

class FileStorageException(
    message: String,
    cause: Throwable? = null,
) : RuntimeException(message, cause)
