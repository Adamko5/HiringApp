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
@Table(name = "candidate_skills")
class CandidateSkillDbo protected constructor() {
    @EmbeddedId
    var id: CandidateSkillId = CandidateSkillId()
        protected set

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId("candidateUserId")
    @JoinColumn(name = "candidate_user_id", nullable = false)
    lateinit var candidateProfile: CandidateProfileDbo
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
        candidateProfile: CandidateProfileDbo,
        skill: SkillDbo,
    ) : this() {
        this.candidateProfile = candidateProfile
        this.skill = skill
        this.id =
            CandidateSkillId(
                candidateUserId = candidateProfile.userId,
                skillId = skill.id,
            )
    }

    @PrePersist
    fun onCreate() {
        if (id.candidateUserId == null || id.skillId == null) {
            id =
                CandidateSkillId(
                    candidateUserId = candidateProfile.userId,
                    skillId = skill.id,
                )
        }

        if (!::createdAt.isInitialized) {
            createdAt = Instant.now()
        }
    }
}
