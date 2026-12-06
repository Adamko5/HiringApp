package com.hiringapp.auth.controller

import com.hiringapp.auth.controller.openapi.AuthenticatedUserSuccessResponse
import com.hiringapp.auth.controller.openapi.CurrentAuthenticatedUserSuccessResponse
import com.hiringapp.auth.controller.openapi.LoginProblemResponses
import com.hiringapp.auth.controller.openapi.MissingAuthenticatedSessionProblemResponse
import com.hiringapp.auth.controller.openapi.RegisterProblemResponses
import com.hiringapp.auth.controller.request.LoginRequest
import com.hiringapp.auth.controller.request.RegisterRequest
import com.hiringapp.auth.controller.request.VerifyEmailRequest
import com.hiringapp.auth.controller.response.CurrentUserResponse
import com.hiringapp.auth.controller.response.toCurrentUserResponse
import com.hiringapp.auth.service.EmailVerificationService
import com.hiringapp.auth.service.LoginAuthenticationService
import com.hiringapp.auth.service.RegistrationService
import com.hiringapp.shared.auth.AuthenticatedUserPrincipal
import com.hiringapp.shared.web.openapi.HiringAppOpenApiFactory
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import jakarta.validation.Valid
import org.springframework.context.annotation.Lazy
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Authentication", description = "Login and session-based authentication endpoints.")
class AuthController(
    @param:Lazy
    private val loginAuthenticationService: LoginAuthenticationService,
    @param:Lazy
    private val registrationService: RegistrationService,
    private val emailVerificationService: EmailVerificationService,
) {
    @PostMapping("/login")
    @Operation(
        summary = "Create an authenticated session",
        description = "Authenticates a user and stores the resulting security context in the session cookie.",
    )
    @AuthenticatedUserSuccessResponse
    @LoginProblemResponses
    fun login(
        @Valid @RequestBody request: LoginRequest,
        httpRequest: HttpServletRequest,
        httpResponse: HttpServletResponse,
    ): CurrentUserResponse =
        loginAuthenticationService
            .login(
                email = request.email,
                password = request.password,
                httpRequest = httpRequest,
                httpResponse = httpResponse,
            ).toCurrentUserResponse()

    @GetMapping("/me")
    @Operation(
        summary = "Get the current authenticated user",
        description = "Returns the user associated with the current authenticated session.",
        security = [SecurityRequirement(name = HiringAppOpenApiFactory.SESSION_COOKIE_SECURITY_SCHEME)],
    )
    @CurrentAuthenticatedUserSuccessResponse
    @MissingAuthenticatedSessionProblemResponse
    fun me(
        @AuthenticationPrincipal
        principal: AuthenticatedUserPrincipal,
    ): CurrentUserResponse = principal.toCurrentUserResponse()

    @PostMapping("/register")
    @Operation(
        summary = "Register a new user account",
        description = "Creates a new user account with the specified role and starts an authenticated session.",
    )
    @AuthenticatedUserSuccessResponse
    @RegisterProblemResponses
    fun register(
        @Valid @RequestBody request: RegisterRequest,
        httpRequest: HttpServletRequest,
        httpResponse: HttpServletResponse,
    ): CurrentUserResponse =
        registrationService.register(
            request = request,
            httpRequest = httpRequest,
            httpResponse = httpResponse,
        )

    @PostMapping("/verify-email")
    @Operation(
        summary = "Verify an email address",
        description = "Verifies a user's email address using a verification token sent via email.",
    )
    @ApiResponse(responseCode = "200", description = "Email verified successfully")
    @ApiResponse(responseCode = "400", description = "Invalid or expired token")
    fun verifyEmail(
        @Valid @RequestBody request: VerifyEmailRequest,
    ): ResponseEntity<Map<String, String>> {
        emailVerificationService.verifyEmail(request.token)
        return ResponseEntity.ok(mapOf("message" to "Email verified successfully"))
    }

    @PostMapping("/logout")
    @Operation(
        summary = "Invalidate the current authenticated session",
        description = "Logs the current user out and clears the session cookie.",
        security = [SecurityRequirement(name = HiringAppOpenApiFactory.SESSION_COOKIE_SECURITY_SCHEME)],
    )
    @ApiResponse(responseCode = "204", description = "Authenticated session invalidated")
    @MissingAuthenticatedSessionProblemResponse
    fun logout(): ResponseEntity<Void> = ResponseEntity.noContent().build()
}
