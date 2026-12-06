package com.hiringapp.candidate.persistence.repository.skill

import com.hiringapp.candidate.persistence.model.skill.SkillDbo
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface SkillRepository : JpaRepository<SkillDbo, UUID> {
    fun findByNameContainingIgnoreCaseOrderByName(query: String): List<SkillDbo>
}
