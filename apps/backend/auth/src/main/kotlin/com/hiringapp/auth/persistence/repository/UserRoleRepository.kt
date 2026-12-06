package com.hiringapp.auth.persistence.repository

import com.hiringapp.auth.persistence.model.UserRoleDbo
import com.hiringapp.auth.persistence.model.UserRoleId
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface UserRoleRepository : JpaRepository<UserRoleDbo, UserRoleId> {
    fun findAllByUserId(userId: UUID): List<UserRoleDbo>
}
