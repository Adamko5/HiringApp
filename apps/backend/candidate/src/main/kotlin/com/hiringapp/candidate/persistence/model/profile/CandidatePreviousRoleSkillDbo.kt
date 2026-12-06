package com.hiringapp.candidate.persistence.model.profile

import com.hiringapp.candidate.persistence.model.skill.SkillDbo
import jakarta.persistence.Column
import jakarta.persistence.EmbeddedId
import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.MapsId
import jakarta.persistence.PrePersist
import jakarta.persistence.Table
import java.time.Instant

@Entity
@Table(name = "candidate_previous_role_skills")
class CandidatePreviousRoleSkillDbo protected constructor() {
    @EmbeddedId
    var id: CandidatePreviousRoleSkillId = CandidatePreviousRoleSkillId()
        protected set

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId("previousRoleId")
    @JoinColumn(name = "previous_role_id", nullable = false)
    lateinit var previousRole: CandidatePreviousRoleDbo
        protected set

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId("skillId")
    @JoinColumn(name = "skill_id", nullable = false)
    lateinit var skill: SkillDbo
        protected set

    @Column(name = "created_at", nullable = false, updatable = false)
    lateinit var createdAt: Instant
        protected set

    constructor(
        previousRole: CandidatePreviousRoleDbo,
        skill: SkillDbo,
    ) : this() {
        this.previousRole = previousRole
        this.skill = skill
        this.id =
            CandidatePreviousRoleSkillId(
                previousRoleId = previousRole.id,
                skillId = skill.id,
            )
    }

    @PrePersist
    fun onCreate() {
        if (id.previousRoleId == null || id.skillId == null) {
            id =
                CandidatePreviousRoleSkillId(
                    previousRoleId = previousRole.id,
                    skillId = skill.id,
                )
        }

        if (!::createdAt.isInitialized) {
            createdAt = Instant.now()
        }
    }
}
