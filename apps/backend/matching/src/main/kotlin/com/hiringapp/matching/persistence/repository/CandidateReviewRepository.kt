package com.hiringapp.matching.persistence.repository

import com.hiringapp.matching.persistence.model.CandidateReviewDbo
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import java.util.UUID

interface CandidateReviewRepository : JpaRepository<CandidateReviewDbo, UUID> {
    @Query(
        "SELECT r FROM CandidateReviewDbo r WHERE r.companyId = :companyId AND r.jobId = :jobId AND r.candidateUserId = :candidateUserId AND r.deletedAt IS NULL",
    )
    fun findActiveByCompanyJobAndCandidate(
        @Param("companyId") companyId: UUID,
        @Param("jobId") jobId: UUID,
        @Param("candidateUserId") candidateUserId: UUID,
    ): CandidateReviewDbo?

    @Query(
        "SELECT r FROM CandidateReviewDbo r WHERE r.companyId = :companyId AND r.jobId IN :jobIds AND r.deletedAt IS NULL",
    )
    fun findActiveByCompanyAndJobs(
        @Param("companyId") companyId: UUID,
        @Param("jobIds") jobIds: Iterable<UUID>,
    ): List<CandidateReviewDbo>

    @Query(
        "SELECT r FROM CandidateReviewDbo r WHERE r.companyId = :companyId AND r.jobId = :jobId AND r.deletedAt IS NULL",
    )
    fun findActiveByCompanyAndJob(
        @Param("companyId") companyId: UUID,
        @Param("jobId") jobId: UUID,
    ): List<CandidateReviewDbo>

    @Query(
        "SELECT r FROM CandidateReviewDbo r WHERE r.companyId = :companyId AND r.jobId = :jobId AND r.shortlisted = true AND r.deletedAt IS NULL",
    )
    fun findShortlistedByCompanyAndJob(
        @Param("companyId") companyId: UUID,
        @Param("jobId") jobId: UUID,
    ): List<CandidateReviewDbo>
}