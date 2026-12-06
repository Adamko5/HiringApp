package com.hiringapp.employer.service.impl.company

import com.fasterxml.jackson.databind.ObjectMapper
import com.hiringapp.employer.exception.job.CompanyAccessDeniedException
import com.hiringapp.employer.exception.job.CompanyNotFoundException
import com.hiringapp.employer.exception.job.CompanyValidationException
import com.hiringapp.employer.persistence.model.job.CompanyDbo
import com.hiringapp.employer.persistence.model.job.CompanyEmployerDbo
import com.hiringapp.employer.persistence.model.job.CompanyEmployerRole
import com.hiringapp.employer.persistence.model.job.CompanyVerificationStatus
import com.hiringapp.employer.persistence.model.job.InviteDbo
import com.hiringapp.employer.persistence.repository.job.CompanyEmployerRepository
import com.hiringapp.employer.persistence.repository.job.CompanyRepository
import com.hiringapp.employer.persistence.repository.job.InviteRepository
import com.hiringapp.employer.persistence.repository.profile.EmployerProfileRepository
import com.hiringapp.employer.service.company.CompanyDetail
import com.hiringapp.employer.service.company.CompanyService
import com.hiringapp.employer.service.company.CreateCompanyCommand
import com.hiringapp.employer.service.company.InviteDetail
import com.hiringapp.employer.service.company.UpdateCompanyCommand
import com.hiringapp.employer.service.notification.EmailInternalClient
import com.hiringapp.employer.service.notification.NotificationInternalClient
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.security.SecureRandom
import java.time.Instant
import java.util.Base64
import java.util.Locale
import java.util.UUID

@Service
class CompanyServiceImpl(
    private val companyRepository: CompanyRepository,
    private val companyEmployerRepository: CompanyEmployerRepository,
    private val inviteRepository: InviteRepository,
    private val employerProfileRepository: EmployerProfileRepository,
    private val notificationClient: NotificationInternalClient,
    private val emailClient: EmailInternalClient,
    private val objectMapper: ObjectMapper,
    @Value("\${app.frontend.base-url}") private val frontendBaseUrl: String,
) : CompanyService {
    @Transactional
    override fun createCompany(
        employerUserId: UUID,
        command: CreateCompanyCommand,
    ): CompanyDetail {
        val existingMemberships = companyEmployerRepository.findByEmployerUserId(employerUserId)
        if (existingMemberships.any { !it.company.isDeleted }) {
            throw CompanyAccessDeniedException("Employer user already belongs to a company")
        }

        val normalizedCompanyName = normalizeCompanyName(command.companyName)
        val company =
            CompanyDbo(
                id = UUID.randomUUID(),
                companyName = normalizedCompanyName,
                description = command.description?.trim()?.takeIf(String::isNotEmpty),
                website = command.website?.trim()?.takeIf(String::isNotEmpty),
                industry = command.industry?.trim()?.takeIf(String::isNotEmpty),
                sizeRange = command.sizeRange?.trim()?.takeIf(String::isNotEmpty),
                location = command.location?.trim()?.takeIf(String::isNotEmpty),
                countryCode = normalizeCountryCode(command.countryCode),
                verificationStatus = CompanyVerificationStatus.UNVERIFIED.name,
            )

        val saved = companyRepository.save(company)

        val membership =
            CompanyEmployerDbo(
                companyId = saved.id,
                employerUserId = employerUserId,
                role = CompanyEmployerRole.ADMIN.name,
            )
        companyEmployerRepository.save(membership)
        syncEmployerProfileCompanyName(employerUserId, saved.companyName)

        return toDetail(saved, CompanyEmployerRole.ADMIN.name)
    }

    @Transactional(readOnly = true)
    override fun getCurrentCompany(employerUserId: UUID): CompanyDetail? {
        val memberships = companyEmployerRepository.findByEmployerUserId(employerUserId)
        val active = memberships.firstOrNull { !it.company.isDeleted } ?: return null
        return toDetail(active.company, active.role)
    }

    @Transactional
    override fun updateCompany(
        employerUserId: UUID,
        command: UpdateCompanyCommand,
    ): CompanyDetail {
        val (company, role) = resolveCompanyWithRole(employerUserId)
        requireAdmin(role, "update company details")

        company.updateDetails(
            companyName = command.companyName?.let(::normalizeCompanyName),
            description = command.description,
            website = command.website,
            industry = command.industry,
            sizeRange = command.sizeRange,
            location = command.location,
            countryCode = command.countryCode,
        )

        val saved = companyRepository.save(company)
        syncEmployerProfileCompanyName(employerUserId, saved.companyName)
        return toDetail(saved, role)
    }

    @Transactional
    override fun inviteEmployer(
        companyId: UUID,
        invitedByUserId: UUID,
        invitedByEmail: String,
        email: String,
    ): InviteDetail {
        val (company, role) = resolveCompanyWithRole(invitedByUserId)
        requireAdmin(role, "invite team members")

        if (company.id != companyId) {
            throw CompanyAccessDeniedException("User does not belong to the specified company")
        }

        val existingInvites = inviteRepository.findByCompanyIdAndStatus(companyId, "PENDING")
        if (existingInvites.any { it.invitedEmail.equals(email, ignoreCase = true) }) {
            throw CompanyAccessDeniedException("An invite for $email is already pending")
        }

        val token = generateInviteToken()
        val invite =
            InviteDbo(
                id = UUID.randomUUID(),
                companyId = companyId,
                invitedEmail = email.trim().lowercase(),
                inviteToken = token,
                invitedByUserId = invitedByUserId,
                expiresAt = Instant.now().plusSeconds(7 * 24 * 60 * 60),
            )

        val saved = inviteRepository.save(invite)

        sendInviteEmail(
            company = company,
            invitedEmail = email.trim().lowercase(),
            inviteToken = token,
            invitedByUserId = invitedByUserId,
            invitedByEmail = invitedByEmail,
        )

        return toInviteDetail(saved)
    }

    @Transactional
    override fun acceptInvite(
        employerUserId: UUID,
        employerEmail: String,
        token: String,
    ): CompanyDetail {
        val invite =
            inviteRepository.findByInviteToken(token)
                ?: throw CompanyAccessDeniedException("Invalid invite token")

        if (invite.status != "PENDING") {
            throw CompanyAccessDeniedException("Invite is no longer valid (${invite.status})")
        }

        if (!invite.invitedEmail.equals(employerEmail.trim(), ignoreCase = true)) {
            throw CompanyAccessDeniedException("This invite was sent to a different email address")
        }

        if (invite.isExpired) {
            invite.expire()
            inviteRepository.save(invite)
            throw CompanyAccessDeniedException("Invite has expired")
        }

        val existingMemberships = companyEmployerRepository.findByEmployerUserId(employerUserId)
        if (existingMemberships.any { !it.company.isDeleted }) {
            throw CompanyAccessDeniedException("You already belong to a company")
        }

        val company =
            companyRepository.findByIdAndDeletedAtIsNull(invite.companyId)
                ?: throw CompanyNotFoundException("Company no longer exists")

        val membership =
            CompanyEmployerDbo(
                companyId = company.id,
                employerUserId = employerUserId,
                role = CompanyEmployerRole.MEMBER.name,
            )
        companyEmployerRepository.save(membership)
        syncEmployerProfileCompanyName(employerUserId, company.companyName)

        invite.accept(employerUserId)
        inviteRepository.save(invite)

        notifyAdminsOfAcceptedInvite(company, employerUserId, employerEmail)

        return toDetail(company, CompanyEmployerRole.MEMBER.name)
    }

    @Transactional
    override fun listPendingInvites(
        companyId: UUID,
        employerUserId: UUID,
    ): List<InviteDetail> {
        companyRepository.findByIdAndDeletedAtIsNull(companyId)
            ?: throw CompanyNotFoundException("Company not found")

        val memberships =
            companyEmployerRepository.findByCompanyIdAndEmployerUserId(companyId, employerUserId)
                ?: throw CompanyAccessDeniedException("User does not belong to this company")

        requireAdmin(memberships.role, "list invites")

        val invites = inviteRepository.findByCompanyIdAndStatus(companyId, "PENDING")
        val (expired, pending) = invites.partition { it.isExpired }
        expired.forEach { it.expire() }
        if (expired.isNotEmpty()) {
            inviteRepository.saveAll(expired)
        }

        return pending.map { toInviteDetail(it) }
    }

    @Transactional
    override fun cancelInvite(
        companyId: UUID,
        employerUserId: UUID,
        inviteId: UUID,
    ) {
        val memberships =
            companyEmployerRepository.findByCompanyIdAndEmployerUserId(companyId, employerUserId)
                ?: throw CompanyAccessDeniedException("User does not belong to this company")

        requireAdmin(memberships.role, "cancel invites")

        val invite =
            inviteRepository
                .findById(inviteId)
                .orElseThrow { CompanyAccessDeniedException("Invite not found") }

        if (invite.companyId != companyId) {
            throw CompanyAccessDeniedException("Invite does not belong to this company")
        }

        if (invite.status != "PENDING") {
            throw CompanyAccessDeniedException("Invite is already ${invite.status}")
        }

        invite.cancel()
        inviteRepository.save(invite)
    }

    private data class CompanyWithRole(
        val company: CompanyDbo,
        val role: String,
    )

    private fun resolveCompanyWithRole(employerUserId: UUID): CompanyWithRole {
        val memberships = companyEmployerRepository.findByEmployerUserId(employerUserId)
        val active =
            memberships.firstOrNull { !it.company.isDeleted }
                ?: throw CompanyAccessDeniedException("User does not belong to any company")
        return CompanyWithRole(company = active.company, role = active.role)
    }

    private fun requireAdmin(
        role: String,
        action: String,
    ) {
        if (role != CompanyEmployerRole.ADMIN.name) {
            throw CompanyAccessDeniedException("Only company admins can $action")
        }
    }

    private fun generateInviteToken(): String {
        val bytes = ByteArray(32)
        SecureRandom().nextBytes(bytes)
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes)
    }

    private fun normalizeCompanyName(companyName: String): String =
        companyName.trim().takeIf { it.isNotBlank() }
            ?: throw CompanyValidationException("Company name is required")

    private fun normalizeCountryCode(countryCode: String?): String? =
        countryCode
            ?.trim()
            ?.takeIf(String::isNotEmpty)
            ?.uppercase(Locale.ROOT)

    private fun syncEmployerProfileCompanyName(
        employerUserId: UUID,
        companyName: String,
    ) {
        val profile = employerProfileRepository.findByUserIdAndDeletedAtIsNull(employerUserId) ?: return
        profile.updateProfile(
            companyName = companyName,
            recruiterName = profile.recruiterName,
            jobTitle = profile.jobTitle,
            department = profile.department,
            phone = profile.phone,
            location = profile.location,
        )
        employerProfileRepository.save(profile)
    }

    private fun toDetail(
        company: CompanyDbo,
        role: String,
    ): CompanyDetail =
        CompanyDetail(
            companyId = company.id,
            companyName = company.companyName,
            sizeRange = company.sizeRange,
            industry = company.industry,
            website = company.website,
            location = company.location,
            countryCode = company.countryCode,
            description = company.description,
            verificationStatus = company.verificationStatus,
            logoUrl = company.logoUrl,
            role = role,
            createdAt = company.createdAt,
            updatedAt = company.updatedAt,
        )

    private fun toInviteDetail(invite: InviteDbo): InviteDetail =
        InviteDetail(
            inviteId = invite.id,
            companyId = invite.companyId,
            invitedEmail = invite.invitedEmail,
            inviteToken = invite.inviteToken,
            status = invite.status,
            invitedByUserId = invite.invitedByUserId,
            expiresAt = invite.expiresAt,
            createdAt = invite.createdAt,
        )

    private fun sendInviteEmail(
        company: CompanyDbo,
        invitedEmail: String,
        inviteToken: String,
        invitedByUserId: UUID,
        invitedByEmail: String,
    ) {
        val acceptUrl = "$frontendBaseUrl/employer/company/accept-invite?token=$inviteToken"

        emailClient.sendTemplate(
            actorUserId = invitedByUserId,
            actorEmail = invitedByEmail,
            to = invitedEmail,
            templateName = "invite_to_company",
            templateVariables = mapOf(
                "companyName" to company.companyName,
                "inviterEmail" to invitedByEmail,
                "acceptUrl" to acceptUrl,
                "expiresInDays" to 7,
            ),
            dedupeKey = "invite-email-${inviteToken}",
            category = "TRANSACTIONAL",
        )
    }

    private fun notifyAdminsOfAcceptedInvite(
        company: CompanyDbo,
        acceptedByUserId: UUID,
        acceptedByEmail: String,
    ) {
        val adminMemberships =
            companyEmployerRepository.findByCompanyIdAndRole(
                company.id,
                CompanyEmployerRole.ADMIN.name,
            )

        for (admin in adminMemberships) {
            if (admin.employerUserId == acceptedByUserId) continue

            notificationClient.createNotification(
                actorUserId = acceptedByUserId,
                actorEmail = acceptedByEmail,
                recipientUserId = admin.employerUserId,
                type = "COMPANY_INVITE_ACCEPTED",
                title = "Team member joined",
                body = "$acceptedByEmail has accepted the invite to ${company.companyName}",
                dedupeKey = "invite-accepted-${company.id}-${acceptedByUserId}",
                // TODO: pass admin email when auth/user service provides user-email lookup
            )
        }
    }
}
