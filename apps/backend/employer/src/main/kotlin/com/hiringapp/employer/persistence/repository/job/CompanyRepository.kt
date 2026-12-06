package com.hiringapp.employer.persistence.repository.job

import com.hiringapp.employer.persistence.model.job.CompanyDbo
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface CompanyRepository : JpaRepository<CompanyDbo, UUID> {
    fun findByIdAndDeletedAtIsNull(id: UUID): CompanyDbo?
}
