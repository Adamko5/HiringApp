package com.hiringapp.matching.service.review

import com.fasterxml.jackson.databind.ObjectMapper
import com.hiringapp.matching.persistence.model.ActorType
import com.hiringapp.matching.persistence.model.CandidateReviewActivityDbo
import com.hiringapp.matching.persistence.model.CandidateReviewDbo
import com.hiringapp.matching.persistence.model.ReviewActivityType
import com.hiringapp.matching.persistence.repository.ReviewActivityRepository
import org.springframework.stereotype.Component
import java.util.UUID

@Component
class ReviewActivityWriter(
    private val activityRepository: ReviewActivityRepository,
    private val objectMapper: ObjectMapper,
) {
    fun write(
        review: CandidateReviewDbo,
        activityType: ReviewActivityType,
        performedByUserId: UUID,
        payload: Map<String, Any>,
        actorType: ActorType = ActorType.EMPLOYER_USER,
    ) {
        activityRepository.save(
            CandidateReviewActivityDbo(
                review = review,
                actorType = actorType,
                actorUserId = performedByUserId,
                activityType = activityType,
                payload = objectMapper.writeValueAsString(payload),
            )
        )
    }
}