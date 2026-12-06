package com.hiringapp.auth.persistence.repository

import com.hiringapp.auth.persistence.model.RoleDbo
import com.hiringapp.shared.auth.RoleCode
import org.springframework.data.jpa.repository.JpaRepository

interface RoleRepository : JpaRepository<RoleDbo, RoleCode>
