package com.hiringapp.employer.controller.response.job

import java.util.UUID

data class SkillSearchResponse(
    val skillId: UUID,
    val name: String,
)
