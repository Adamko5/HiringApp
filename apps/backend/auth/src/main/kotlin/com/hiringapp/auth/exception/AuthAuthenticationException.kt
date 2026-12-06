package com.hiringapp.auth.exception

sealed class AuthAuthenticationException(
    message: String,
) : RuntimeException(message)

class InvalidCredentialsException : AuthAuthenticationException("Invalid email or password.")

class AccountDisabledException : AuthAuthenticationException("This account is disabled.")
