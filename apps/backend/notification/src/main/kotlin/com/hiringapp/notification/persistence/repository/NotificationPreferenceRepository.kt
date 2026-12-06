package com.hiringapp.notification.persistence.repository

import com.hiringapp.notification.persistence.model.NotificationPreferenceDbo
import com.hiringapp.notification.persistence.model.NotificationPreferenceId
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface NotificationPreferenceRepository : JpaRepository<NotificationPreferenceDbo, NotificationPreferenceId> {
    fun findByUserId(userId: UUID): List<NotificationPreferenceDbo>
}
