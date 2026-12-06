package com.hiringapp.candidate.persistence.model.profile

import jakarta.persistence.Column
import jakarta.persistence.Embeddable
import java.io.Serializable
import java.util.UUID

@Embeddable
data class CandidatePreviousRoleSkillId(
    @Column(name = "previous_role_id", nullable = false)
    var previousRoleId: UUID? = null,
    @Column(name = "skill_id", nullable = false)
    var skillId: UUID? = null,
) : Serializable {
    companion object {
        private const val serialVersionUID: Long = 1L
    }
}
