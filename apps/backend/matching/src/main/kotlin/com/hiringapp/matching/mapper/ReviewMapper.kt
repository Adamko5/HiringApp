package com.hiringapp.matching.mapper

import com.hiringapp.matching.controller.response.ReviewResponse
import com.hiringapp.matching.persistence.model.CandidateReviewDbo
import com.hiringapp.matching.persistence.model.CandidateReviewStatus
import org.springframework.stereotype.Component
import tech.mappie.api.ObjectMappie

@Component
class ReviewMapper : ObjectMappie<CandidateReviewDbo, ReviewResponse>() {
    override fun map(from: CandidateReviewDbo): ReviewResponse {
        val allowed = allowedNextStatuses(from.status)
        return mapping {
            ReviewResponse::status fromValue from.status.name
            ReviewResponse::canChangeStatus fromValue allowed.isNotEmpty()
            ReviewResponse::allowedNextStatuses fromValue allowed.map { it.name }
        }
    }

    companion object {
        fun allowedNextStatuses(current: CandidateReviewStatus): List<CandidateReviewStatus> =
            CandidateReviewStatus.entries.filter { it != current }
    }
}