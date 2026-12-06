package com.hiringapp.auth.controller.response

import com.hiringapp.shared.auth.AuthenticatedUserPrincipal

data class CurrentUserResponse(
    val userId: String,
    val email: String,
    val displayName: String,
    val roles: List<String>,
    val status: String,
)

fun AuthenticatedUserPrincipal.toCurrentUserResponse(): CurrentUserResponse =
    CurrentUserResponse(
        userId = userId.toString(),
        email = email,
        displayName = displayName,
        roles =
            roles
                .asSequence()
                .map { role -> role.name }
                .sorted()
                .toList(),
        status = status.name,
    )
