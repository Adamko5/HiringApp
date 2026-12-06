package com.hiringapp.storage.mapper

import com.hiringapp.storage.persistence.model.FileDbo
import com.hiringapp.storage.service.FileMetadata
import org.springframework.stereotype.Component
import tech.mappie.api.ObjectMappie

@Component
class FileMapper : ObjectMappie<FileDbo, FileMetadata>() {
    override fun map(from: FileDbo): FileMetadata = mapping {}

    fun toMetadata(file: FileDbo): FileMetadata = map(file)
}
