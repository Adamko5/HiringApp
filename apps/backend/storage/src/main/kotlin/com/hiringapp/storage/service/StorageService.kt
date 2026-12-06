package com.hiringapp.storage.service

import java.util.UUID

interface StorageService {
    fun upload(command: UploadFileCommand): FileMetadata

    fun readMetadata(
        fileId: UUID,
        userId: UUID,
    ): FileMetadata

    fun download(
        fileId: UUID,
        userId: UUID,
    ): StoredFileDownload
}
