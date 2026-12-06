package com.hiringapp.email.persistence.model

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.Id
import jakarta.persistence.Table
import org.hibernate.annotations.ColumnTransformer
import org.hibernate.annotations.JdbcTypeCode
import org.hibernate.type.SqlTypes
import java.time.Instant
import java.util.UUID

@Entity
@Table(name = "email_outbox")
class EmailOutbox(
    @Id
    val id: UUID = UUID.randomUUID(),

    @Column(name = "to_email", nullable = false)
    val toEmail: String,

    @Column(name = "to_user_id")
    val toUserId: UUID? = null,

    @Enumerated(EnumType.STRING)
    @Column(name = "email_category", nullable = false)
    val emailCategory: EmailCategory = EmailCategory.TRANSACTIONAL,

    @Column(nullable = false)
    val subject: String,

    @Column(name = "template_name", nullable = false)
    val templateName: String,

    @Column(name = "html_body", columnDefinition = "text")
    var htmlBody: String? = null,

    @Column(name = "text_body", columnDefinition = "text")
    var textBody: String? = null,

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "template_variables", columnDefinition = "jsonb", nullable = false)
    @ColumnTransformer(write = "?::jsonb")
    val templateVariables: String = "{}",

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    var status: OutboxStatus = OutboxStatus.PENDING,

    @Column(name = "provider_message_id")
    var providerMessageId: String? = null,

    @Column(name = "sent_at")
    var sentAt: Instant? = null,

    @Column(name = "delivered_at")
    var deliveredAt: Instant? = null,

    @Column(name = "bounced_at")
    var bouncedAt: Instant? = null,

    @Column(name = "complaint_at")
    var complaintAt: Instant? = null,

    @Column(name = "retry_count")
    var retryCount: Int = 0,

    @Column(name = "last_error", columnDefinition = "text")
    var lastError: String? = null,

    @Column(name = "dedupe_key")
    val dedupeKey: String? = null,

    @Column(name = "created_at", nullable = false, updatable = false)
    val createdAt: Instant = Instant.now(),

    @Column(name = "updated_at", nullable = false)
    var updatedAt: Instant = Instant.now()
)