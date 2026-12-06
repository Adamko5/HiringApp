package com.hiringapp.employer.service.profile

import com.hiringapp.shared.auth.RoleCode
import java.util.UUID

data class EmployerProfileAccountContext(
    val userId: UUID,
    val email: String,
    val displayName: String,
    val roles: Set<RoleCode>,
)
