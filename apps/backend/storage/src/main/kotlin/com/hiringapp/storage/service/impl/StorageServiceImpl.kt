package com.hiringapp.storage.service.impl

import com.hiringapp.storage.config.StorageProperties
import com.hiringapp.storage.exception.FileNotFoundException
import com.hiringapp.storage.exception.FileStorageException
import com.hiringapp.storage.exception.InvalidFileUploadException
import com.hiringapp.storage.mapper.FileMapper
import com.hiringapp.storage.persistence.model.FileDbo
import com.hiringapp.storage.persistence.repository.FileRepository
import com.hiringapp.storage.service.FileMetadata
import com.hiringapp.storage.service.StorageService
import com.hiringapp.storage.service.StoredFileDownload
import com.hiringapp.storage.service.UploadFileCommand
import com.hiringapp.storage.storage.ObjectStorageAdapter
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.text.Normalizer
import java.util.Locale
import java.util.UUID

@Service
class StorageServiceImpl(
    private val fileRepository: FileRepository,
    private val fileMapper: FileMapper,
    private val objectStorageAdapter: ObjectStorageAdapter,
    private val storageProperties: StorageProperties,
) : StorageService {
    @Transactional
    override fun upload(command: UploadFileCommand): FileMetadata {
        val fileId = UUID.randomUUID()
        val filename = sanitizeFilename(command.filename)
        val contentType = normalizeContentType(command.contentType)
        val content = command.inputStream.use { inputStream -> inputStream.readBytes() }

        validateUpload(
            command = command,
            filename = filename,
            contentType = contentType,
            content = content,
        )

        val storageKey = "users/${command.userId}/$fileId/$filename"

        try {
            objectStorageAdapter.putObject(
                storageKey = storageKey,
                contentType = contentType,
                size = command.size,
                inputStream = content.inputStream(),
            )
        } catch (error: RuntimeException) {
            throw FileStorageException("Unable to store the uploaded file right now.", error)
        }

        return fileRepository
            .save(
                FileDbo(
                    id = fileId,
                    userId = command.userId,
                    filename = filename,
                    contentType = contentType,
                    size = command.size,
                    storageKey = storageKey,
                ),
            ).let(fileMapper::toMetadata)
    }

    @Transactional(readOnly = true)
    override fun readMetadata(
        fileId: UUID,
        userId: UUID,
    ): FileMetadata =
        fileRepository
            .findByIdAndUserId(fileId, userId)
            ?.let(fileMapper::toMetadata)
            ?: throw FileNotFoundException(fileId)

    @Transactional(readOnly = true)
    override fun download(
        fileId: UUID,
        userId: UUID,
    ): StoredFileDownload {
        val metadata = readMetadata(fileId, userId)

        val inputStream =
            try {
                objectStorageAdapter.getObject(metadata.storageKey)
            } catch (error: RuntimeException) {
                throw FileStorageException("Unable to read the requested file right now.", error)
            }

        return StoredFileDownload(
            metadata = metadata,
            inputStream = inputStream,
        )
    }

    private fun validateUpload(
        command: UploadFileCommand,
        filename: String,
        contentType: String,
        content: ByteArray,
    ) {
        if (command.size <= 0) {
            throw InvalidFileUploadException("Uploaded file must not be empty.")
        }

        if (command.size > storageProperties.maxFileSizeBytes) {
            throw InvalidFileUploadException("Uploaded file exceeds the maximum allowed size.")
        }

        if (content.size.toLong() != command.size) {
            throw InvalidFileUploadException("Uploaded file size does not match the received content.")
        }

        if (!storageProperties.allowedContentTypes.contains(contentType)) {
            throw InvalidFileUploadException("Uploaded file type is not supported.")
        }

        val policy = uploadPolicies[contentType] ?: throw InvalidFileUploadException("Uploaded file type is not supported.")
        val extension = filename.substringAfterLast('.', missingDelimiterValue = "").lowercase(Locale.ROOT)
        if (extension !in policy.extensions) {
            throw InvalidFileUploadException("Uploaded file extension does not match the declared file type.")
        }

        if (!policy.matches(content.copyOfRange(0, minOf(MAX_SIGNATURE_BYTES, content.size)))) {
            throw InvalidFileUploadException("Uploaded file contents do not match the declared file type.")
        }
    }

    private fun sanitizeFilename(filename: String): String {
        val normalized =
            Normalizer
                .normalize(filename.trim(), Normalizer.Form.NFKD)
                .replace("\\p{M}+".toRegex(), "")
                .replace("[^A-Za-z0-9._-]+".toRegex(), "-")
                .trim('-', '.', '_')
                .take(180)

        return normalized.ifBlank { "upload" }
    }

    private fun normalizeContentType(contentType: String): String =
        contentType
            .substringBefore(';')
            .trim()
            .lowercase(Locale.ROOT)

    private data class UploadPolicy(
        val extensions: Set<String>,
        val matches: (ByteArray) -> Boolean,
    )

    companion object {
        private const val MAX_SIGNATURE_BYTES = 16

        private val uploadPolicies =
            mapOf(
                "image/jpeg" to
                    UploadPolicy(setOf("jpg", "jpeg")) { header ->
                        header.size >= 3 &&
                            header[0] == 0xFF.toByte() &&
                            header[1] == 0xD8.toByte() &&
                            header[2] == 0xFF.toByte()
                    },
                "image/png" to
                    UploadPolicy(setOf("png")) { header ->
                        header.size >= 8 &&
                            header[0] == 0x89.toByte() &&
                            header[1] == 0x50.toByte() &&
                            header[2] == 0x4E.toByte() &&
                            header[3] == 0x47.toByte() &&
                            header[4] == 0x0D.toByte() &&
                            header[5] == 0x0A.toByte() &&
                            header[6] == 0x1A.toByte() &&
                            header[7] == 0x0A.toByte()
                    },
                "image/webp" to
                    UploadPolicy(setOf("webp")) { header ->
                        header.size >= 12 &&
                            header.copyOfRange(0, 4).contentEquals("RIFF".toByteArray()) &&
                            header.copyOfRange(8, 12).contentEquals("WEBP".toByteArray())
                    },
                "application/pdf" to
                    UploadPolicy(setOf("pdf")) { header ->
                        header.size >= 5 && header.copyOfRange(0, 5).contentEquals("%PDF-".toByteArray())
                    },
            )
    }
}
