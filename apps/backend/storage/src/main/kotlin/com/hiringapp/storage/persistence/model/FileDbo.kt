package com.hiringapp.storage.persistence.model

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.PrePersist
import jakarta.persistence.Table
import java.time.Instant
import java.util.UUID

@Entity
@Table(name = "files")
class FileDbo protected constructor() {
    @Id
    @Column(nullable = false, updatable = false)
    lateinit var id: UUID
        protected set

    @Column(name = "user_id", nullable = false, updatable = false)
    lateinit var userId: UUID
        protected set

    @Column(nullable = false, length = 255)
    lateinit var filename: String
        protected set

    @Column(name = "content_type", nullable = false, length = 120)
    lateinit var contentType: String
        protected set

    @Column(nullable = false)
    var size: Long = 0
        protected set

    @Column(name = "storage_key", nullable = false, length = 512, unique = true)
    lateinit var storageKey: String
        protected set

    @Column(name = "created_at", nullable = false, updatable = false)
    lateinit var createdAt: Instant
        protected set

    constructor(
        id: UUID,
        userId: UUID,
        filename: String,
        contentType: String,
        size: Long,
        storageKey: String,
    ) : this() {
        this.id = id
        this.userId = userId
        this.filename = filename
        this.contentType = contentType
        this.size = size
        this.storageKey = storageKey
    }

    @PrePersist
    fun onCreate() {
        if (!::createdAt.isInitialized) {
            createdAt = Instant.now()
        }
    }
}
