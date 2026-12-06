package com.hiringapp.notification.persistence.model

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import org.hibernate.annotations.ColumnTransformer
import org.hibernate.annotations.JdbcTypeCode
import org.hibernate.type.SqlTypes
import java.time.Instant
import java.util.UUID

@Entity
@Table(name = "notifications")
class NotificationDbo(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    val id: UUID? = null,
    @Column(name = "recipient_user_id", nullable = false)
    val recipientUserId: UUID,
    @Column(name = "type", nullable = false)
    val type: String,
    @Column(name = "title", nullable = false)
    val title: String,
    @Column(name = "body")
    val body: String? = null,
    @Column(name = "payload", columnDefinition = "jsonb", nullable = false)
    @JdbcTypeCode(SqlTypes.JSON)
    @ColumnTransformer(write = "?::jsonb")
    val payload: String = "{}",
    @Column(name = "dedupe_key")
    val dedupeKey: String? = null,
    @Column(name = "read_at")
    val readAt: Instant? = null,
    @Column(name = "created_at", nullable = false, updatable = false)
    val createdAt: Instant = Instant.now(),
)
