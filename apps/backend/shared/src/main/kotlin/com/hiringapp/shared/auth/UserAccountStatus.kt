package com.hiringapp.shared.auth

enum class UserAccountStatus {
    ACTIVE,
    DISABLED,
    ;

    val isLoginAllowed: Boolean
        get() = this == ACTIVE
}
