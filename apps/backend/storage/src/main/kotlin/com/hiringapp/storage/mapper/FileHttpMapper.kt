package com.hiringapp.storage.mapper

import com.hiringapp.storage.controller.response.FileResponse
import com.hiringapp.storage.service.FileMetadata
import org.springframework.stereotype.Component
import tech.mappie.api.ObjectMappie

@Component
class FileHttpMapper : ObjectMappie<FileMetadata, FileResponse>() {
    override fun map(from: FileMetadata): FileResponse = mapping {}

    fun toResponse(metadata: FileMetadata): FileResponse = map(metadata)
}
