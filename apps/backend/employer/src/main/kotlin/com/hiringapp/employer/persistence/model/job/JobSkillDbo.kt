package com.hiringapp.employer.persistence.model.job

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import jakarta.persistence.Id
import jakarta.persistence.IdClass
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.PrePersist
import jakarta.persistence.Table
import java.time.Instant
import java.util.UUID

@Entity
@Table(name = "job_skills")
@IdClass(JobSkillId::class)
class JobSkillDbo protected constructor() {
    @Id
    @Column(name = "job_id", nullable = false)
    lateinit var jobId: UUID
        protected set

    @Id
    @Column(name = "skill_id", nullable = false)
    lateinit var skillId: UUID
        protected set

    @Column(name = "requirement_level", nullable = false, length = 40)
    lateinit var requirementLevel: String
        protected set

    @Column(name = "created_at", nullable = false, updatable = false)
    lateinit var createdAt: Instant
        protected set

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "job_id", insertable = false, updatable = false)
    lateinit var job: JobDbo
        protected set

    constructor(
        jobId: UUID,
        skillId: UUID,
        requirementLevel: String,
    ) : this() {
        this.jobId = jobId
        this.skillId = skillId
        this.requirementLevel = requirementLevel
    }

    @PrePersist
    fun onCreate() {
        if (!::createdAt.isInitialized) {
            createdAt = Instant.now()
        }
    }
}

data class JobSkillId(
    val jobId: UUID = UUID(0, 0),
    val skillId: UUID = UUID(0, 0),
)
