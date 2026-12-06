package com.hiringapp.matching.mapper

import com.hiringapp.matching.controller.response.InvitationResponse
import com.hiringapp.matching.persistence.model.CandidateReviewInvitationDbo
import org.springframework.stereotype.Component
import tech.mappie.api.ObjectMappie

@Component
class InvitationMapper : ObjectMappie<CandidateReviewInvitationDbo, InvitationResponse>() {
    override fun map(from: CandidateReviewInvitationDbo): InvitationResponse =
        mapping {
            InvitationResponse::status fromValue from.status.name
        }
}