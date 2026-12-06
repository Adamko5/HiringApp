package com.hiringapp.matching.persistence.repository

import com.hiringapp.matching.persistence.model.CandidateInterestDigestItemDbo
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import java.util.UUID

interface DigestItemRepository : JpaRepository<CandidateInterestDigestItemDbo, UUID> {
    @Modifying
    @Query("UPDATE CandidateInterestDigestItemDbo d SET d.status = 'CLAIMED', d.digestWindowStart = :windowStart, d.digestWindowEnd = :windowEnd, d.claimedAt = CURRENT_TIMESTAMP WHERE d.status = 'PENDING' AND d.recipientUserId = :recipientUserId")
    fun claimPendingForRecipient(
        @Param("recipientUserId") recipientUserId: UUID,
        @Param("windowStart") windowStart: java.time.Instant,
        @Param("windowEnd") windowEnd: java.time.Instant,
    ): Int
}