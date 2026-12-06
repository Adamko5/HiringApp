package com.hiringapp.auth.controller.request

import com.hiringapp.shared.auth.RoleCode
import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Pattern

data class RegisterRequest(
    @field:Email val email: String,
    @field:NotBlank val password: String,
    @field:NotBlank val displayName: String,
    @field:Pattern(
        regexp = "^(CANDIDATE|EMPLOYER)$",
        message = "Role must be either CANDIDATE or EMPLOYER",
    )
    val role: String,
) {
    @get:Schema(hidden = true)
    val roleCode: RoleCode
        get() = RoleCode.valueOf(role)
}
