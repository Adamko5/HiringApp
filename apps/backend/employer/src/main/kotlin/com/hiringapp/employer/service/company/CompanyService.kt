package com.hiringapp.employer.service.company

import java.util.UUID

interface CompanyService {
    fun createCompany(
        employerUserId: UUID,
        command: CreateCompanyCommand,
    ): CompanyDetail

    fun getCurrentCompany(employerUserId: UUID): CompanyDetail?

    fun updateCompany(
        employerUserId: UUID,
        command: UpdateCompanyCommand,
    ): CompanyDetail

    fun inviteEmployer(
        companyId: UUID,
        invitedByUserId: UUID,
        invitedByEmail: String,
        email: String,
    ): InviteDetail

    fun acceptInvite(
        employerUserId: UUID,
        employerEmail: String,
        token: String,
    ): CompanyDetail

    fun listPendingInvites(
        companyId: UUID,
        employerUserId: UUID,
    ): List<InviteDetail>

    fun cancelInvite(
        companyId: UUID,
        employerUserId: UUID,
        inviteId: UUID,
    )
}
