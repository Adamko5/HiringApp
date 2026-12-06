package com.hiringapp.email.persistence

import com.hiringapp.email.persistence.model.EmailOutbox
import com.hiringapp.email.persistence.model.OutboxStatus
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import java.util.UUID

@Repository
interface EmailOutboxRepository : JpaRepository<EmailOutbox, UUID> {

    fun findByDedupeKey(dedupeKey: String): List<EmailOutbox>

    @Query("SELECT e FROM EmailOutbox e WHERE e.status = :status ORDER BY e.createdAt ASC")
    fun findPendingBatch(status: OutboxStatus = OutboxStatus.PENDING, pageable: Pageable): List<EmailOutbox>

    @Query(
        "SELECT e FROM EmailOutbox e " +
        "WHERE e.status IN ('SENT', 'DELIVERED') AND e.createdAt < :cutoff"
    )
    fun findDeliveredBefore(cutoff: java.time.Instant): List<EmailOutbox>

    fun findByProviderMessageId(providerMessageId: String): EmailOutbox?
}
