package com.hiringapp.employer.service.impl.company

import com.fasterxml.jackson.databind.ObjectMapper
import com.hiringapp.employer.exception.job.CompanyAccessDeniedException
import com.hiringapp.employer.persistence.model.job.CompanyDbo
import com.hiringapp.employer.persistence.model.job.CompanyEmployerDbo
import com.hiringapp.employer.persistence.model.job.CompanyVerificationStatus
import com.hiringapp.employer.persistence.model.job.InviteDbo
import com.hiringapp.employer.persistence.repository.job.CompanyEmployerRepository
import com.hiringapp.employer.persistence.repository.job.CompanyRepository
import com.hiringapp.employer.persistence.repository.job.InviteRepository
import com.hiringapp.employer.persistence.repository.profile.EmployerProfileRepository
import com.hiringapp.employer.service.company.CreateCompanyCommand
import com.hiringapp.employer.service.notification.EmailInternalClient
import com.hiringapp.employer.service.notification.NotificationInternalClient
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.ArgumentMatchers.any
import org.mockito.Mock
import org.mockito.Mockito.`when`
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.eq
import org.mockito.kotlin.isNull
import org.mockito.kotlin.verify
import java.lang.reflect.Field
import java.time.Instant
import java.util.UUID

@ExtendWith(MockitoExtension::class)
class CompanyServiceImplTest {
    @Mock
    private lateinit var companyRepository: CompanyRepository

    @Mock
    private lateinit var companyEmployerRepository: CompanyEmployerRepository

    @Mock
    private lateinit var inviteRepository: InviteRepository

    @Mock
    private lateinit var employerProfileRepository: EmployerProfileRepository

    @Mock
    private lateinit var notificationClient: NotificationInternalClient

    @Mock
    private lateinit var emailClient: EmailInternalClient

    private val objectMapper = ObjectMapper()

    private lateinit var service: CompanyServiceImpl

    private val employerId = UUID.fromString("00000000-0000-0000-0000-000000000001")
    private val adminId = UUID.fromString("00000000-0000-0000-0000-000000000002")
    private val companyId = UUID.fromString("00000000-0000-0000-0000-000000000010")
    private val inviteId = UUID.fromString("00000000-0000-0000-0000-000000000020")

    @BeforeEach
    fun setUp() {
        service =
            CompanyServiceImpl(
                companyRepository = companyRepository,
                companyEmployerRepository = companyEmployerRepository,
                inviteRepository = inviteRepository,
                employerProfileRepository = employerProfileRepository,
                notificationClient = notificationClient,
                emailClient = emailClient,
                objectMapper = objectMapper,
                frontendBaseUrl = "http://localhost:5173",
            )
    }

    @Test
    fun `createCompany creates unverified company and admin membership`() {
        `when`(companyEmployerRepository.findByEmployerUserId(employerId)).thenReturn(emptyList())
        `when`(companyRepository.save(any(CompanyDbo::class.java))).thenAnswer {
            (it.arguments[0] as CompanyDbo).also(::timestamp)
        }
        `when`(employerProfileRepository.findByUserIdAndDeletedAtIsNull(employerId)).thenReturn(null)

        val detail =
            service.createCompany(
                employerId,
                CreateCompanyCommand(
                    companyName = "  Acme Corp  ",
                    description = null,
                    website = null,
                    industry = null,
                    sizeRange = null,
                    location = null,
                    countryCode = "sk",
                ),
            )

        assertEquals("Acme Corp", detail.companyName)
        assertEquals("SK", detail.countryCode)
        assertEquals(CompanyVerificationStatus.UNVERIFIED.name, detail.verificationStatus)
        assertEquals("ADMIN", detail.role)
        verify(companyEmployerRepository).save(any(CompanyEmployerDbo::class.java))
    }

    @Test
    fun `createCompany rejects user with active company`() {
        val company = company()
        `when`(companyEmployerRepository.findByEmployerUserId(employerId)).thenReturn(listOf(membership(company)))

        assertThrows(CompanyAccessDeniedException::class.java) {
            service.createCompany(
                employerId,
                CreateCompanyCommand("Acme", null, null, null, null, null, null),
            )
        }
    }

    @Test
    fun `acceptInvite rejects mismatched email`() {
        val invite =
            InviteDbo(
                id = inviteId,
                companyId = companyId,
                invitedEmail = "invited@example.com",
                inviteToken = "token",
                invitedByUserId = employerId,
                expiresAt = Instant.now().plusSeconds(3600),
            )
        timestampInvite(invite)
        `when`(inviteRepository.findByInviteToken("token")).thenReturn(invite)

        assertThrows(CompanyAccessDeniedException::class.java) {
            service.acceptInvite(employerId, "other@example.com", "token")
        }
    }

    @Test
    fun `acceptInvite notifies company admins`() {
        val company = company()
        val invite =
            InviteDbo(
                id = inviteId,
                companyId = companyId,
                invitedEmail = "new@example.com",
                inviteToken = "token",
                invitedByUserId = adminId,
                expiresAt = Instant.now().plusSeconds(3600),
            )
        timestampInvite(invite)

        `when`(inviteRepository.findByInviteToken("token")).thenReturn(invite)
        `when`(companyEmployerRepository.findByEmployerUserId(employerId)).thenReturn(emptyList())
        `when`(companyRepository.findByIdAndDeletedAtIsNull(companyId)).thenReturn(company)
        `when`(employerProfileRepository.findByUserIdAndDeletedAtIsNull(employerId)).thenReturn(null)
        `when`(companyEmployerRepository.findByCompanyIdAndRole(companyId, "ADMIN"))
            .thenReturn(listOf(membership(company, adminId)))

        service.acceptInvite(employerId, "new@example.com", "token")

        verify(notificationClient).createNotification(
            actorUserId = eq(employerId),
            actorEmail = eq("new@example.com"),
            recipientUserId = eq(adminId),
            type = eq("COMPANY_INVITE_ACCEPTED"),
            title = eq("Team member joined"),
            body = eq("new@example.com has accepted the invite to Acme"),
            payload = eq("{}"),
            dedupeKey = eq("invite-accepted-$companyId-$employerId"),
            recipientEmail = isNull(),
        )
    }

    @Test
    fun `listPendingInvites expires stale pending invites`() {
        val company = company()
        val membership = membership(company)
        val expired =
            InviteDbo(
                id = inviteId,
                companyId = companyId,
                invitedEmail = "old@example.com",
                inviteToken = "old-token",
                invitedByUserId = employerId,
                expiresAt = Instant.now().minusSeconds(1),
            )
        timestampInvite(expired)

        `when`(companyRepository.findByIdAndDeletedAtIsNull(companyId)).thenReturn(company)
        `when`(companyEmployerRepository.findByCompanyIdAndEmployerUserId(companyId, employerId)).thenReturn(membership)
        `when`(inviteRepository.findByCompanyIdAndStatus(companyId, "PENDING")).thenReturn(listOf(expired))

        val result = service.listPendingInvites(companyId, employerId)

        assertEquals(emptyList<Any>(), result)
        verify(inviteRepository).saveAll(listOf(expired))
    }

    private fun company(): CompanyDbo =
        CompanyDbo(
            id = companyId,
            companyName = "Acme",
            verificationStatus = CompanyVerificationStatus.UNVERIFIED.name,
        ).also(::timestamp)

    private fun membership(
        company: CompanyDbo,
        userId: UUID = employerId,
    ): CompanyEmployerDbo =
        CompanyEmployerDbo(
            companyId = company.id,
            employerUserId = userId,
            role = "ADMIN",
        ).also {
            setField(it, "company", company)
            setField(it, "joinedAt", Instant.now())
        }

    private fun timestamp(company: CompanyDbo) {
        setField(company, "createdAt", Instant.now())
        setField(company, "updatedAt", Instant.now())
    }

    private fun timestampInvite(invite: InviteDbo) {
        setField(invite, "createdAt", Instant.now())
    }

    private fun setField(
        target: Any,
        fieldName: String,
        value: Any?,
    ) {
        val field: Field = target.javaClass.getDeclaredField(fieldName)
        field.isAccessible = true
        field.set(target, value)
    }
}
