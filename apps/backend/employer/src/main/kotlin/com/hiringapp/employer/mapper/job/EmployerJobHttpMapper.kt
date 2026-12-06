package com.hiringapp.employer.mapper.job

import com.hiringapp.employer.controller.request.job.CreateJobRequest
import com.hiringapp.employer.controller.request.job.JobSkillRequest
import com.hiringapp.employer.controller.request.job.UpdateJobRequest
import com.hiringapp.employer.controller.response.job.CompanyAccessResponse
import com.hiringapp.employer.controller.response.job.CompanySummaryResponse
import com.hiringapp.employer.controller.response.job.JobAllowedActionsResponse
import com.hiringapp.employer.controller.response.job.JobDetailResponse
import com.hiringapp.employer.controller.response.job.JobManagerResponse
import com.hiringapp.employer.controller.response.job.JobSkillResponse
import com.hiringapp.employer.controller.response.job.JobSummaryResponse
import com.hiringapp.employer.controller.response.job.JobWorkspaceResponse
import com.hiringapp.employer.controller.response.job.SkillSearchResponse
import com.hiringapp.employer.service.job.CreateJobCommand
import com.hiringapp.employer.service.job.JobDetail
import com.hiringapp.employer.service.job.JobSkillCommand
import com.hiringapp.employer.service.job.JobSummary
import com.hiringapp.employer.service.job.JobWorkspace
import com.hiringapp.employer.service.job.SkillSearchResult
import com.hiringapp.employer.service.job.UpdateJobCommand
import org.springframework.stereotype.Component
import tech.mappie.api.ObjectMappie

@Component
class EmployerJobHttpMapper {
    fun toCreateCommand(request: CreateJobRequest): CreateJobCommand = CreateJobRequestMapper.map(request)

    fun toUpdateCommand(request: UpdateJobRequest): UpdateJobCommand = UpdateJobRequestMapper.map(request)

    fun toResponse(workspace: JobWorkspace): JobWorkspaceResponse {
        val stateName =
            when (workspace.state) {
                is com.hiringapp.employer.service.job.WorkspaceState.Ready -> "READY"
                is com.hiringapp.employer.service.job.WorkspaceState.NoCompany -> "NO_COMPANY"
                is com.hiringapp.employer.service.job.WorkspaceState.ViewerOnly -> "VIEWER_ONLY"
                is com.hiringapp.employer.service.job.WorkspaceState.ProfileMissing -> "PROFILE_MISSING"
            }
        return JobWorkspaceResponse(
            employerUserId = workspace.employerUserId,
            state = stateName,
            companies =
                workspace.companies.map { company ->
                    CompanyAccessResponse(
                        companyId = company.companyId,
                        companyName = company.companyName,
                        verificationStatus = company.verificationStatus,
                        role = company.role,
                        canCreate = company.canCreate,
                        canPublish = company.canPublish,
                    )
                },
            activeJobCount = workspace.activeJobCount,
            activeJobs = workspace.activeJobs.map { toSummaryResponse(it) },
        )
    }

    fun toSummaryResponse(summary: JobSummary): JobSummaryResponse = JobSummaryResponseMapper.map(summary)

    fun toDetailResponse(detail: JobDetail): JobDetailResponse = JobDetailResponseMapper.map(detail)

    fun toSkillSearchResponse(result: SkillSearchResult): SkillSearchResponse = SkillSearchResponseMapper.map(result)

    private object CreateJobRequestMapper : ObjectMappie<CreateJobRequest, CreateJobCommand>() {
        override fun map(from: CreateJobRequest): CreateJobCommand = mapping {}
    }

    private object UpdateJobRequestMapper : ObjectMappie<UpdateJobRequest, UpdateJobCommand>() {
        override fun map(from: UpdateJobRequest): UpdateJobCommand = mapping {}
    }

    private object SkillCommandMapper : ObjectMappie<JobSkillRequest, JobSkillCommand>() {
        override fun map(from: JobSkillRequest): JobSkillCommand = mapping {}
    }

    private object CompanyAccessResponseMapper : ObjectMappie<com.hiringapp.employer.service.job.CompanyAccess, CompanyAccessResponse>() {
        override fun map(from: com.hiringapp.employer.service.job.CompanyAccess): CompanyAccessResponse = mapping {}
    }

    private object JobSummaryResponseMapper : ObjectMappie<JobSummary, JobSummaryResponse>() {
        override fun map(from: JobSummary): JobSummaryResponse = mapping {}
    }

    private object JobDetailResponseMapper : ObjectMappie<JobDetail, JobDetailResponse>() {
        override fun map(from: JobDetail): JobDetailResponse = mapping {}
    }

    private object CompanySummaryResponseMapper :
        ObjectMappie<com.hiringapp.employer.service.job.CompanySummary, CompanySummaryResponse>() {
        override fun map(from: com.hiringapp.employer.service.job.CompanySummary): CompanySummaryResponse = mapping {}
    }

    private object JobSkillResponseMapper : ObjectMappie<com.hiringapp.employer.service.job.JobSkillDetail, JobSkillResponse>() {
        override fun map(from: com.hiringapp.employer.service.job.JobSkillDetail): JobSkillResponse = mapping {}
    }

    private object JobManagerResponseMapper :
        ObjectMappie<com.hiringapp.employer.service.job.JobManagerSummary, JobManagerResponse>() {
        override fun map(from: com.hiringapp.employer.service.job.JobManagerSummary): JobManagerResponse = mapping {}
    }

    private object JobAllowedActionsResponseMapper :
        ObjectMappie<com.hiringapp.employer.service.job.JobAllowedActions, JobAllowedActionsResponse>() {
        override fun map(from: com.hiringapp.employer.service.job.JobAllowedActions): JobAllowedActionsResponse = mapping {}
    }

    private object SkillSearchResponseMapper : ObjectMappie<SkillSearchResult, SkillSearchResponse>() {
        override fun map(from: SkillSearchResult): SkillSearchResponse = mapping {}
    }
}
