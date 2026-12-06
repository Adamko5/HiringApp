package com.hiringapp.storage.config

import org.springframework.boot.context.properties.ConfigurationProperties

@ConfigurationProperties(prefix = "app.storage")
data class StorageProperties(
    val maxFileSizeBytes: Long = 10 * 1024 * 1024,
    val allowedContentTypes: Set<String> =
        setOf(
            "image/jpeg",
            "image/png",
            "image/webp",
            "application/pdf",
        ),
    val s3: S3StorageProperties,
)

data class S3StorageProperties(
    val endpoint: String,
    val region: String,
    val bucket: String,
    val accessKey: String,
    val secretKey: String,
    val pathStyleAccess: Boolean = true,
)
