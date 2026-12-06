package com.hiringapp.candidate.mapper.skill

import com.hiringapp.candidate.controller.response.profile.CandidateSkillResponse
import com.hiringapp.candidate.persistence.model.skill.SkillDbo
import org.springframework.stereotype.Component
import tech.mappie.api.ObjectMappie

@Component
class SkillHttpMapper : ObjectMappie<SkillDbo, CandidateSkillResponse>() {
    override fun map(from: SkillDbo): CandidateSkillResponse = mapping {}

    fun toResponse(skill: SkillDbo): CandidateSkillResponse = map(skill)
}
