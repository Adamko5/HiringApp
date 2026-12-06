package com.hiringapp.employer.persistence.model.job

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.Instant
import java.util.UUID

/**
 * Read-only mapping to shared.skills for employer-side skill search.
 */
@Entity
@Table(name = "skills", schema = "shared")
class SkillDbo protected constructor() {
    @Id
    @Column(nullable = false, updatable = false)
    lateinit var id: UUID
        protected set

    @Column(nullable = false, length = 120, unique = true)
    lateinit var name: String
        protected set

    @Column(name = "created_at", nullable = false, updatable = false)
    lateinit var createdAt: Instant
        protected set
}
