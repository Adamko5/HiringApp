package com.hiringapp.auth.persistence.repository

import com.hiringapp.auth.persistence.model.UserAccountDbo
import org.springframework.data.jpa.repository.EntityGraph
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface UserAccountRepository : JpaRepository<UserAccountDbo, UUID> {
    @EntityGraph(attributePaths = ["userRoles", "userRoles.role"])
    fun findByEmail(email: String): UserAccountDbo?
}
