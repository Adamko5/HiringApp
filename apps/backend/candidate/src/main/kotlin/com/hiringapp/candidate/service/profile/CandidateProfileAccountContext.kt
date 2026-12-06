package com.hiringapp.candidate.service.profile

import com.hiringapp.shared.auth.RoleCode
import java.util.UUID

data class CandidateProfileAccountContext(
    val userId: UUID,
    val email: String,
    val displayName: String,
    val roles: Set<RoleCode>,
)
