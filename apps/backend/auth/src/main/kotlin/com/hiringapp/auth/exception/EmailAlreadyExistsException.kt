package com.hiringapp.auth.exception

class EmailAlreadyExistsException(
    email: String,
) : RuntimeException("A user with email '$email' already exists.") {
    val emailValue: String = email
}
