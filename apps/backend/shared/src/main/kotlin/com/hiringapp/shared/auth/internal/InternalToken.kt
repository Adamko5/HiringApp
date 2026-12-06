package com.hiringapp.shared.auth.internal

import com.hiringapp.shared.auth.AuthenticatedUserPrincipal
import com.hiringapp.shared.auth.RoleCode
import com.hiringapp.shared.auth.UserAccountStatus
import java.util.UUID

/**
 * The deserialized content of a valid internal token.
 */
data class InternalToken(
    val userId: UUID,
    val email: String,
    val displayName: String,
    val roles: Set<RoleCode>,
    val status: UserAccountStatus,
)

/**
 * Converts this internal token into the standard [AuthenticatedUserPrincipal] used
 * by Spring Security throughout the backend.
 */
fun InternalToken.toAuthenticatedUserPrincipal(): AuthenticatedUserPrincipal =
    AuthenticatedUserPrincipal(
        userId = userId,
        email = email,
        displayName = displayName,
        roles = roles,
        status = status,
    )
