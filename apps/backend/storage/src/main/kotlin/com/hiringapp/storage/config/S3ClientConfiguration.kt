package com.hiringapp.storage.config

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider
import software.amazon.awssdk.core.checksums.RequestChecksumCalculation
import software.amazon.awssdk.core.checksums.ResponseChecksumValidation
import software.amazon.awssdk.regions.Region
import software.amazon.awssdk.services.s3.S3Client
import software.amazon.awssdk.services.s3.S3Configuration
import java.net.URI

@Configuration(proxyBeanMethods = false)
class S3ClientConfiguration {
    @Bean
    fun s3Client(storageProperties: StorageProperties): S3Client {
        val s3 = storageProperties.s3

        return S3Client
            .builder()
            .endpointOverride(URI.create(s3.endpoint))
            .region(Region.of(s3.region))
            .requestChecksumCalculation(RequestChecksumCalculation.WHEN_REQUIRED)
            .responseChecksumValidation(ResponseChecksumValidation.WHEN_REQUIRED)
            .serviceConfiguration(
                S3Configuration
                    .builder()
                    .chunkedEncodingEnabled(false)
                    .expectContinueEnabled(false)
                    .build(),
            )
            .credentialsProvider(
                StaticCredentialsProvider.create(
                    AwsBasicCredentials.create(s3.accessKey, s3.secretKey),
                ),
            ).forcePathStyle(s3.pathStyleAccess)
            .build()
    }
}
