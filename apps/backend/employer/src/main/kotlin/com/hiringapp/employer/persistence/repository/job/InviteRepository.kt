package com.hiringapp.employer.persistence.repository.job

import com.hiringapp.employer.persistence.model.job.InviteDbo
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface InviteRepository : JpaRepository<InviteDbo, UUID> {
    fun findByCompanyId(companyId: UUID): List<InviteDbo>

    fun findByInviteToken(token: String): InviteDbo?

    fun findByCompanyIdAndStatus(
        companyId: UUID,
        status: String,
    ): List<InviteDbo>
}
