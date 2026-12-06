package com.hiringapp.shared.auth

object AuthenticatedUserHeaders {
    const val USER_ID: String = "X-HiringApp-User-Id"
    const val EMAIL: String = "X-HiringApp-User-Email"
    const val DISPLAY_NAME: String = "X-HiringApp-User-Display-Name"
    const val ROLES: String = "X-HiringApp-User-Roles"
    const val STATUS: String = "X-HiringApp-User-Status"

    const val ROLES_SEPARATOR: String = ","
}
