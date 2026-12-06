package com.hiringapp.matching.persistence.repository

import com.hiringapp.matching.persistence.model.SavedCandidateDbo
import com.hiringapp.matching.persistence.model.SavedCandidateId
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface SavedCandidateRepository : JpaRepository<SavedCandidateDbo, SavedCandidateId> {
    fun existsByEmployerUserIdAndJobIdAndCandidateUserId(
        employerUserId: UUID,
        jobId: UUID,
        candidateUserId: UUID,
    ): Boolean

    fun findByEmployerUserIdAndJobId(
        employerUserId: UUID,
        jobId: UUID,
    ): List<SavedCandidateDbo>

    fun countByEmployerUserIdAndJobId(
        employerUserId: UUID,
        jobId: UUID,
    ): Long

    fun deleteByEmployerUserIdAndJobIdAndCandidateUserId(
        employerUserId: UUID,
        jobId: UUID,
        candidateUserId: UUID,
    )

    fun deleteByJobIdAndCandidateUserId(
        jobId: UUID,
        candidateUserId: UUID,
    )
}
