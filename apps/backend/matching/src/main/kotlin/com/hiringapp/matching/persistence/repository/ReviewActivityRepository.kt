package com.hiringapp.matching.persistence.repository

import com.hiringapp.matching.persistence.model.CandidateReviewActivityDbo
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import java.util.UUID

interface ReviewActivityRepository : JpaRepository<CandidateReviewActivityDbo, UUID> {
    @Query(
        "SELECT a FROM CandidateReviewActivityDbo a WHERE a.reviewId = :reviewId ORDER BY a.occurredAt DESC, a.id DESC",
    )
    fun findActiveByReviewId(
        @Param("reviewId") reviewId: UUID,
    ): List<CandidateReviewActivityDbo>

    @Query(
        "SELECT a FROM CandidateReviewActivityDbo a WHERE a.reviewId IN :reviewIds ORDER BY a.occurredAt DESC, a.id DESC",
    )
    fun findByReviewIds(
        @Param("reviewIds") reviewIds: Set<UUID>,
    ): List<CandidateReviewActivityDbo>
}
