package com.hiringapp.matching.service.review

import com.hiringapp.matching.client.EmployerMatchingCompanyResponse
import com.hiringapp.matching.client.EmployerMatchingContextResponse
import com.hiringapp.matching.client.MatchingDownstreamClient
import com.hiringapp.shared.auth.AuthenticatedUserPrincipal
import org.springframework.stereotype.Component
import java.util.UUID

@Component
class ReviewValidation(
    private val downstreamClient: MatchingDownstreamClient,
) {
    fun requireCompany(company: EmployerMatchingCompanyResponse?): UUID {
        if (company == null) throw IllegalStateException("No company associated with employer")
        if (company.verificationStatus != "VERIFIED") throw IllegalStateException("Company is not verified")
        return company.companyId
    }

    fun requireJobInCompany(
        principal: AuthenticatedUserPrincipal,
        employer: EmployerMatchingContextResponse,
        jobId: UUID,
        companyId: UUID,
    ) {
        employer.jobs.firstOrNull { it.jobId == jobId }
            ?: throw IllegalStateException("Job $jobId does not belong to this employer's company")
        val detail = downstreamClient.readJobContext(principal, jobId)
        if (detail.companyId != companyId) throw IllegalStateException("Job belongs to a different company")
    }

    fun requireMutator(employer: EmployerMatchingContextResponse, jobId: UUID) {
        val role = employer.company?.role ?: throw IllegalStateException("No company role assigned")
        if (role == "VIEWER") throw IllegalStateException("Viewer role cannot mutate reviews")
        if (role == "MEMBER" && employer.jobs.none { it.jobId == jobId }) {
            throw IllegalStateException("Member cannot access unmanaged job $jobId")
        }
    }
}