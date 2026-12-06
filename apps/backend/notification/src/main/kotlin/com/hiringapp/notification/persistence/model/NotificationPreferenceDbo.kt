package com.hiringapp.notification.persistence.model

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.IdClass
import jakarta.persistence.Table
import java.io.Serializable
import java.time.Instant
import java.util.UUID

@Entity
@Table(name = "notification_preferences")
@IdClass(NotificationPreferenceId::class)
class NotificationPreferenceDbo(
    @Id
    @Column(name = "user_id", nullable = false)
    val userId: UUID,
    @Id
    @Column(name = "notification_type", nullable = false)
    val notificationType: String,
    @Id
    @Column(name = "channel", nullable = false)
    val channel: String,
    @Column(name = "enabled", nullable = false)
    val enabled: Boolean,
    @Column(name = "updated_at", nullable = false)
    val updatedAt: Instant = Instant.now(),
)

data class NotificationPreferenceId(
    val userId: UUID = UUID(0, 0),
    val notificationType: String = "",
    val channel: String = "",
) : Serializable
