package com.hiringapp.matching.persistence.repository

import com.hiringapp.matching.persistence.model.CandidateReviewInvitationDbo
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import java.util.UUID

interface InvitationRepository : JpaRepository<CandidateReviewInvitationDbo, UUID> {
    @Query(
        "SELECT i FROM CandidateReviewInvitationDbo i WHERE i.reviewId = :reviewId ORDER BY i.createdAt DESC",
    )
    fun findByReviewId(
        @Param("reviewId") reviewId: UUID,
    ): List<CandidateReviewInvitationDbo>

    @Query(
        "SELECT i FROM CandidateReviewInvitationDbo i WHERE i.companyId = :companyId AND i.jobId = :jobId AND i.candidateUserId = :candidateUserId AND i.status = 'PENDING'",
    )
    fun findPendingByCompanyJobAndCandidate(
        @Param("companyId") companyId: UUID,
        @Param("jobId") jobId: UUID,
        @Param("candidateUserId") candidateUserId: UUID,
    ): CandidateReviewInvitationDbo?

    @Query(
        "SELECT i FROM CandidateReviewInvitationDbo i WHERE i.candidateUserId = :candidateUserId ORDER BY i.createdAt DESC",
    )
    fun findByCandidateUserId(
        @Param("candidateUserId") candidateUserId: UUID,
    ): List<CandidateReviewInvitationDbo>
}