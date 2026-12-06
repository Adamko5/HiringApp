package com.hiringapp.matching.mapper

import com.fasterxml.jackson.databind.ObjectMapper
import com.hiringapp.matching.controller.response.ActivityResponse
import com.hiringapp.matching.persistence.model.CandidateReviewActivityDbo
import org.springframework.stereotype.Component
import tech.mappie.api.ObjectMappie

@Component
class ActivityMapper(
    private val objectMapper: ObjectMapper,
) : ObjectMappie<CandidateReviewActivityDbo, ActivityResponse>() {
    override fun map(from: CandidateReviewActivityDbo): ActivityResponse =
        mapping {
            ActivityResponse::actorType fromValue from.actorType.name
            ActivityResponse::activityType fromValue from.activityType.name
            ActivityResponse::payload fromValue safeParsePayload(from.payload)
        }

    private fun safeParsePayload(raw: String): Map<String, String> =
        try {
            @Suppress("UNCHECKED_CAST")
            (objectMapper.readValue(raw, Map::class.java) as Map<String, Any>).mapValues { it.value.toString() }
        } catch (_: Exception) {
            emptyMap()
        }
}