package com.hiringapp.employer.persistence.repository.job

import com.hiringapp.employer.persistence.model.job.SkillDbo
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface EmployerSkillRepository : JpaRepository<SkillDbo, UUID> {
    fun findByNameContainingIgnoreCaseOrderByName(query: String): List<SkillDbo>
}
