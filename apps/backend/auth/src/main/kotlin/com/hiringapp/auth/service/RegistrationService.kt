package com.hiringapp.auth.service

import com.hiringapp.auth.client.ProfileProvisioningClient
import com.hiringapp.auth.controller.request.RegisterRequest
import com.hiringapp.auth.controller.response.CurrentUserResponse
import com.hiringapp.auth.controller.response.toCurrentUserResponse
import com.hiringapp.auth.exception.EmailAlreadyExistsException
import com.hiringapp.auth.persistence.model.UserAccountDbo
import com.hiringapp.auth.persistence.model.UserRoleDbo
import com.hiringapp.auth.persistence.repository.RoleRepository
import com.hiringapp.auth.persistence.repository.UserAccountRepository
import com.hiringapp.shared.auth.UserAccountStatus
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.slf4j.LoggerFactory
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

@Service
class RegistrationService(
    private val userAccountRepository: UserAccountRepository,
    private val roleRepository: RoleRepository,
    private val passwordEncoder: PasswordEncoder,
    private val loginAuthenticationService: LoginAuthenticationService,
    private val profileProvisioningClient: ProfileProvisioningClient,
    private val emailVerificationService: EmailVerificationService,
) {
    private val log = LoggerFactory.getLogger(javaClass)

    @Transactional
    fun register(
        request: RegisterRequest,
        httpRequest: HttpServletRequest,
        httpResponse: HttpServletResponse,
    ): CurrentUserResponse {
        val normalizedEmail = request.email.trim().lowercase(java.util.Locale.ROOT)

        if (userAccountRepository.findByEmail(normalizedEmail) != null) {
            throw EmailAlreadyExistsException(normalizedEmail)
        }

        val encodedPassword = passwordEncoder.encode(request.password)!!

        val userAccount =
            UserAccountDbo(
                id = UUID.randomUUID(),
                email = normalizedEmail,
                displayName = request.displayName.trim(),
                passwordHash = encodedPassword,
                status = UserAccountStatus.ACTIVE,
            )

        val role =
            roleRepository.getReferenceById(request.roleCode)

        userAccount.userRoles.add(UserRoleDbo(user = userAccount, role = role))

        userAccountRepository.save(userAccount)

        val principal =
            loginAuthenticationService.login(
                email = normalizedEmail,
                password = request.password,
                httpRequest = httpRequest,
                httpResponse = httpResponse,
            )

        // Provision an initial profile in the target service.
        // Failures are logged and swallowed — the user can still sign in
        // and complete their profile later.
        profileProvisioningClient.provisionProfile(
            userId = userAccount.id,
            displayName = request.displayName.trim(),
            role = request.roleCode,
        )

        // Send verification email — best-effort, failure logged and swallowed.
        runCatching {
            emailVerificationService.sendVerificationEmail(
                userId = userAccount.id,
                userEmail = normalizedEmail,
                displayName = request.displayName.trim(),
            )
        }.onFailure { e ->
            log.warn("Failed to send verification email for user={}: {}", userAccount.id, e.message)
        }

        return principal.toCurrentUserResponse()
    }
}