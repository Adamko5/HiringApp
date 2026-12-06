package com.hiringapp.employer.persistence.repository.job

import com.hiringapp.employer.persistence.model.job.CompanyEmployerDbo
import com.hiringapp.employer.persistence.model.job.CompanyEmployerId
import org.springframework.data.jpa.repository.EntityGraph
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface CompanyEmployerRepository : JpaRepository<CompanyEmployerDbo, CompanyEmployerId> {
    @EntityGraph(attributePaths = ["company"])
    fun findByEmployerUserId(employerUserId: UUID): List<CompanyEmployerDbo>

    @EntityGraph(attributePaths = ["company"])
    fun findByCompanyIdAndEmployerUserId(
        companyId: UUID,
        employerUserId: UUID,
    ): CompanyEmployerDbo?

    fun findByCompanyIdAndRole(
        companyId: UUID,
        role: String,
    ): List<CompanyEmployerDbo>
}
