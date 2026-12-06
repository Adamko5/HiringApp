package com.hiringapp.candidate.controller.response.skill

import com.hiringapp.candidate.controller.response.profile.CandidateSkillResponse

data class CandidateSkillSearchResponse(
    val skills: List<CandidateSkillResponse>,
)
