package com.hiringapp.matching.persistence.repository

import com.hiringapp.matching.persistence.model.CandidateReviewNoteDbo
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import java.util.UUID

interface ReviewNoteRepository : JpaRepository<CandidateReviewNoteDbo, UUID> {
    @Query(
        "SELECT n FROM CandidateReviewNoteDbo n WHERE n.reviewId = :reviewId AND n.deletedAt IS NULL ORDER BY n.createdAt DESC, n.id DESC",
    )
    fun findActiveByReviewId(
        @Param("reviewId") reviewId: UUID,
    ): List<CandidateReviewNoteDbo>

    @Query(
        "SELECT n FROM CandidateReviewNoteDbo n WHERE n.reviewId = :reviewId AND n.deletedAt IS NULL AND n.id < :cursor ORDER BY n.createdAt DESC, n.id DESC",
    )
    fun findActiveByReviewIdCursor(
        @Param("reviewId") reviewId: UUID,
        @Param("cursor") cursor: UUID,
    ): List<CandidateReviewNoteDbo>

    @Query(
        "SELECT n FROM CandidateReviewNoteDbo n WHERE n.reviewId = :reviewId AND n.id = :noteId AND n.deletedAt IS NULL",
    )
    fun findActiveByIdAndReviewId(
        @Param("noteId") noteId: UUID,
        @Param("reviewId") reviewId: UUID,
    ): CandidateReviewNoteDbo?

    @Query(
        "SELECT n FROM CandidateReviewNoteDbo n WHERE n.reviewId = :reviewId AND n.authorEmployerUserId = :authorId AND n.clientRequestId = :clientRequestId AND n.deletedAt IS NULL",
    )
    fun findActiveByReviewAndAuthorAndClientRequestId(
        @Param("reviewId") reviewId: UUID,
        @Param("authorId") authorId: UUID,
        @Param("clientRequestId") clientRequestId: UUID,
    ): CandidateReviewNoteDbo?
}
