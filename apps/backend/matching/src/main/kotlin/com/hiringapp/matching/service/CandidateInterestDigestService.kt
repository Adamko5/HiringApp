package com.hiringapp.matching.service

import com.hiringapp.matching.persistence.model.CandidateInterestDigestItemDbo
import com.hiringapp.matching.persistence.repository.DigestItemRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

@Service
class CandidateInterestDigestService(
    private val digestItemRepository: DigestItemRepository,
) {
    @Transactional
    fun addInterestEvent(
        interestEventId: UUID,
        employerUserId: UUID,
        companyId: UUID,
        jobId: UUID,
        candidateUserId: UUID,
        reviewId: UUID,
        source: String,
    ) {
        digestItemRepository.save(
            CandidateInterestDigestItemDbo(
                interestEventId = interestEventId,
                recipientUserId = employerUserId,
                companyId = companyId,
                jobId = jobId,
                candidateUserId = candidateUserId,
                reviewId = reviewId,
                source = source,
            )
        )
    }
}