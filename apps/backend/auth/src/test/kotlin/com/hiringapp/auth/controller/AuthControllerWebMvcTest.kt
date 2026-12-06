package com.hiringapp.auth.controller

import com.hiringapp.auth.config.SecurityConfig
import com.hiringapp.auth.security.AuthenticatedUserDetails
import com.hiringapp.auth.service.CredentialAuthenticationService
import com.hiringapp.auth.service.EmailVerificationService
import com.hiringapp.auth.service.LoginAuthenticationService
import com.hiringapp.auth.service.RegistrationService
import com.hiringapp.shared.auth.AuthenticatedUserPrincipal
import com.hiringapp.shared.auth.RoleCode
import com.hiringapp.shared.auth.UserAccountStatus
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockito.ArgumentCaptor
import org.mockito.Mockito
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.TestConfiguration
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Import
import org.springframework.context.annotation.Primary
import org.springframework.http.MediaType
import org.springframework.mock.web.MockHttpSession
import org.springframework.security.authentication.AuthenticationManager
import org.springframework.security.authentication.BadCredentialsException
import org.springframework.security.authentication.DisabledException
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.Authentication
import org.springframework.security.core.context.SecurityContextImpl
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication
import org.springframework.security.web.authentication.session.ChangeSessionIdAuthenticationStrategy
import org.springframework.security.web.authentication.session.SessionAuthenticationStrategy
import org.springframework.security.web.context.HttpSessionSecurityContextRepository
import org.springframework.security.web.context.SecurityContextRepository
import org.springframework.test.context.TestPropertySource
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.get
import org.springframework.test.web.servlet.post
import java.util.UUID

@WebMvcTest(controllers = [AuthController::class])
@Import(SecurityConfig::class, AuthExceptionHandler::class, AuthControllerWebMvcTest.TestAuthConfiguration::class)
@TestPropertySource(
    properties = [
        "server.servlet.session.cookie.name=HIRINGAPP_SESSION",
    ],
)
class AuthControllerWebMvcTest {
    @Autowired
    private lateinit var mockMvc: MockMvc

    @Autowired
    private lateinit var authenticationManager: AuthenticationManager

    @BeforeEach
    fun resetAuthenticationManager() {
        Mockito.reset(authenticationManager)
    }

    @Test
    fun `login creates an authenticated session and returns the current user`() {
        val principal =
            authenticatedPrincipal(
                email = "admin@example.com",
                roles = setOf(RoleCode.EMPLOYER, RoleCode.ADMINISTRATOR),
            )

        Mockito
            .`when`(authenticationManager.authenticate(Mockito.any(Authentication::class.java)))
            .thenReturn(successfulAuthentication(principal))

        val result =
            mockMvc
                .post("/api/auth/login") {
                    contentType = MediaType.APPLICATION_JSON
                    content =
                        loginRequestJson(
                            email = "ADMIN@EXAMPLE.COM",
                            password = "Password123!",
                        )
                }.andExpect {
                    status { isOk() }
                    content { contentTypeCompatibleWith(MediaType.APPLICATION_JSON) }
                    jsonPath("$.email") { value("admin@example.com") }
                    jsonPath("$.roles[0]") { value("ADMINISTRATOR") }
                    jsonPath("$.roles[1]") { value("EMPLOYER") }
                }.andReturn()

        val authenticationCaptor = ArgumentCaptor.forClass(Authentication::class.java)
        Mockito.verify(authenticationManager).authenticate(authenticationCaptor.capture())
        assertThat(authenticationCaptor.value.name).isEqualTo("admin@example.com")

        val session = result.request.getSession(false)
        assertThat(session).isNotNull()
        assertThat(
            session?.getAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY),
        ).isNotNull()
        assertThat(session?.id).isNotBlank()
    }

    @Test
    fun `login returns unauthorized for invalid credentials`() {
        Mockito
            .`when`(authenticationManager.authenticate(Mockito.any(Authentication::class.java)))
            .thenThrow(BadCredentialsException("Invalid credentials"))

        val result =
            mockMvc
                .post("/api/auth/login") {
                    contentType = MediaType.APPLICATION_JSON
                    content =
                        loginRequestJson(
                            email = "admin@example.com",
                            password = "wrong-password",
                        )
                }.andExpect {
                    status { isUnauthorized() }
                    content { contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON) }
                    jsonPath("$.title") { value("Authentication failed") }
                    jsonPath("$.detail") { value("Invalid email or password.") }
                }.andReturn()

        assertThat(result.request.getSession(false)).isNull()
    }

    @Test
    fun `login returns forbidden for disabled accounts`() {
        Mockito
            .`when`(authenticationManager.authenticate(Mockito.any(Authentication::class.java)))
            .thenThrow(DisabledException("Account disabled"))

        val result =
            mockMvc
                .post("/api/auth/login") {
                    contentType = MediaType.APPLICATION_JSON
                    content =
                        loginRequestJson(
                            email = "disabled@example.com",
                            password = "Password123!",
                        )
                }.andExpect {
                    status { isForbidden() }
                    content { contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON) }
                    jsonPath("$.title") { value("Account disabled") }
                    jsonPath("$.detail") { value("This account is disabled.") }
                }.andReturn()

        assertThat(result.request.getSession(false)).isNull()
    }

    @Test
    fun `me returns the authenticated user`() {
        val principal =
            authenticatedPrincipal(
                email = "candidate@example.com",
                roles = setOf(RoleCode.CANDIDATE, RoleCode.ADMINISTRATOR),
            )

        mockMvc
            .get("/api/auth/me") {
                with(
                    authentication(
                        UsernamePasswordAuthenticationToken.authenticated(
                            principal,
                            null,
                            principal.authorities(),
                        ),
                    ),
                )
            }.andExpect {
                status { isOk() }
                content { contentTypeCompatibleWith(MediaType.APPLICATION_JSON) }
                jsonPath("$.email") { value("candidate@example.com") }
                jsonPath("$.roles[0]") { value("ADMINISTRATOR") }
                jsonPath("$.roles[1]") { value("CANDIDATE") }
            }
    }

    @Test
    fun `logout invalidates the authenticated session`() {
        val principal = authenticatedPrincipal(email = "employer@example.com", roles = setOf(RoleCode.EMPLOYER))
        val session = authenticatedSession(principal)

        mockMvc
            .post("/api/auth/logout") {
                this.session = session
            }.andExpect {
                status { isNoContent() }
            }

        assertThat(session.isInvalid).isTrue()
    }

    private fun successfulAuthentication(principal: AuthenticatedUserPrincipal): Authentication =
        UsernamePasswordAuthenticationToken.authenticated(
            AuthenticatedUserDetails(
                principal = principal,
                passwordHash = "{noop}ignored",
            ),
            null,
            principal.authorities(),
        )

    private fun authenticatedSession(principal: AuthenticatedUserPrincipal): MockHttpSession {
        val authentication =
            UsernamePasswordAuthenticationToken.authenticated(
                principal,
                null,
                principal.authorities(),
            )
        val context = SecurityContextImpl(authentication)

        return MockHttpSession().apply {
            setAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY, context)
        }
    }

    private fun authenticatedPrincipal(
        email: String,
        roles: Set<RoleCode>,
        status: UserAccountStatus = UserAccountStatus.ACTIVE,
    ): AuthenticatedUserPrincipal =
        AuthenticatedUserPrincipal(
            userId = UUID.fromString("33333333-3333-4333-8333-333333333333"),
            email = email,
            displayName = "Demo User",
            roles = roles,
            status = status,
        )

    private fun loginRequestJson(
        email: String,
        password: String,
    ): String =
        """
        {"email":"$email","password":"$password"}
        """.trimIndent()

    @TestConfiguration(proxyBeanMethods = false)
    class TestAuthConfiguration {
        @Bean
        @Primary
        fun authenticationManager(): AuthenticationManager = Mockito.mock(AuthenticationManager::class.java)

        @Bean
        fun credentialAuthenticationService(authenticationManager: AuthenticationManager): CredentialAuthenticationService =
            CredentialAuthenticationService(authenticationManager)

        @Bean
        fun loginAuthenticationService(
            credentialAuthenticationService: CredentialAuthenticationService,
            securityContextRepository: SecurityContextRepository,
            sessionAuthenticationStrategy: SessionAuthenticationStrategy,
        ): LoginAuthenticationService =
            LoginAuthenticationService(
                credentialAuthenticationService = credentialAuthenticationService,
                securityContextRepository = securityContextRepository,
                sessionAuthenticationStrategy = sessionAuthenticationStrategy,
            )

        @Bean
        fun securityContextRepository(): SecurityContextRepository =
            HttpSessionSecurityContextRepository().apply {
                setDisableUrlRewriting(true)
            }

        @Bean
        fun sessionAuthenticationStrategy(): SessionAuthenticationStrategy = ChangeSessionIdAuthenticationStrategy()

        @Bean
        fun registrationService(): RegistrationService = Mockito.mock(RegistrationService::class.java)

        @Bean
        fun emailVerificationService(): EmailVerificationService = Mockito.mock(EmailVerificationService::class.java)
    }
}
