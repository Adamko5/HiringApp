package com.hiringapp.storage.persistence.repository

import com.hiringapp.storage.persistence.model.FileDbo
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface FileRepository : JpaRepository<FileDbo, UUID> {
    fun findByIdAndUserId(
        id: UUID,
        userId: UUID,
    ): FileDbo?
}
