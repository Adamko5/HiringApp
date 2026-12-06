package com.hiringapp.notification.persistence.repository

import com.hiringapp.notification.persistence.model.NotificationDbo
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import java.time.Instant
import java.util.UUID

interface NotificationRepository : JpaRepository<NotificationDbo, UUID> {
    fun findByRecipientUserIdAndId(
        recipientUserId: UUID,
        id: UUID,
    ): NotificationDbo?

    fun findByRecipientUserIdOrderByCreatedAtDesc(
        recipientUserId: UUID,
        pageable: Pageable,
    ): Page<NotificationDbo>

    @Query(
        """
        SELECT n FROM NotificationDbo n
        WHERE n.recipientUserId = :recipientUserId
        AND n.readAt IS NULL
        ORDER BY n.createdAt DESC
        """,
    )
    fun findUnreadByRecipientUserId(
        @Param("recipientUserId") recipientUserId: UUID,
        pageable: Pageable,
    ): Page<NotificationDbo>

    @Query("SELECT COUNT(n) FROM NotificationDbo n WHERE n.recipientUserId = :recipientUserId AND n.readAt IS NULL")
    fun countUnreadByRecipientUserId(
        @Param("recipientUserId") recipientUserId: UUID,
    ): Long

    fun findByRecipientUserIdAndDedupeKey(
        recipientUserId: UUID,
        dedupeKey: String,
    ): NotificationDbo?

    @Modifying
    @Query("UPDATE NotificationDbo n SET n.readAt = :now WHERE n.recipientUserId = :recipientUserId AND n.id = :id AND n.readAt IS NULL")
    fun markOneAsRead(
        @Param("recipientUserId") recipientUserId: UUID,
        @Param("id") id: UUID,
        @Param("now") now: Instant,
    ): Int

    @Modifying
    @Query("UPDATE NotificationDbo n SET n.readAt = :now WHERE n.recipientUserId = :recipientUserId AND n.readAt IS NULL")
    fun markAllAsRead(
        @Param("recipientUserId") recipientUserId: UUID,
        @Param("now") now: Instant,
    ): Int

    @Modifying
    @Query("DELETE FROM NotificationDbo n WHERE n.readAt IS NOT NULL AND n.readAt < :cutoff")
    fun deleteReadOlderThan(
        @Param("cutoff") cutoff: Instant,
    ): Int

    @Modifying
    @Query("DELETE FROM NotificationDbo n WHERE n.readAt IS NULL AND n.createdAt < :cutoff")
    fun deleteUnreadOlderThan(
        @Param("cutoff") cutoff: Instant,
    ): Int
}
