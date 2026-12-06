package com.hiringapp.storage.storage

import com.hiringapp.storage.config.StorageProperties
import org.springframework.stereotype.Component
import software.amazon.awssdk.core.sync.RequestBody
import software.amazon.awssdk.services.s3.S3Client
import software.amazon.awssdk.services.s3.model.GetObjectRequest
import software.amazon.awssdk.services.s3.model.PutObjectRequest
import java.io.InputStream

@Component
class S3StorageAdapter(
    private val s3Client: S3Client,
    storageProperties: StorageProperties,
) : ObjectStorageAdapter {
    private val bucket = storageProperties.s3.bucket

    override fun putObject(
        storageKey: String,
        contentType: String,
        size: Long,
        inputStream: InputStream,
    ) {
        val request =
            PutObjectRequest
                .builder()
                .bucket(bucket)
                .key(storageKey)
                .contentType(contentType)
                .contentLength(size)
                .build()

        s3Client.putObject(request, RequestBody.fromInputStream(inputStream, size))
    }

    override fun getObject(storageKey: String): InputStream {
        val request =
            GetObjectRequest
                .builder()
                .bucket(bucket)
                .key(storageKey)
                .build()

        return s3Client.getObject(request)
    }
}
