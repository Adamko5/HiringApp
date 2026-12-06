package com.hiringapp.matching.mapper

import com.hiringapp.matching.controller.response.NoteResponse
import com.hiringapp.matching.persistence.model.CandidateReviewNoteDbo
import org.springframework.stereotype.Component
import tech.mappie.api.ObjectMappie

@Component
class NoteMapper : ObjectMappie<CandidateReviewNoteDbo, NoteResponse>() {
    override fun map(from: CandidateReviewNoteDbo): NoteResponse =
        mapping {
            NoteResponse::visibility fromValue from.visibility.name
        }
}