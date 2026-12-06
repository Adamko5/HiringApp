package com.hiringapp.shared.auth

enum class RoleCode {
    CANDIDATE,
    EMPLOYER,
    ADMINISTRATOR,
    ;

    val authority: String
        get() = "ROLE_$name"
}
