package com.hiringapp.employer.persistence.repository.profile

import com.hiringapp.employer.persistence.model.profile.EmployerProfileDbo
import org.springframework.data.jpa.repository.JpaRepository
import java.util.Optional
import java.util.UUID

interface EmployerProfileRepository : JpaRepository<EmployerProfileDbo, UUID> {
    fun findByUserIdAndDeletedAtIsNull(userId: UUID): EmployerProfileDbo?

    fun findDetailedByUserIdAndDeletedAtIsNull(userId: UUID): EmployerProfileDbo?
}
