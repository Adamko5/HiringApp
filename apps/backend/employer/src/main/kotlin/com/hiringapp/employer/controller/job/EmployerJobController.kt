package com.hiringapp.employer.controller.job

import com.hiringapp.employer.controller.request.job.CreateJobRequest
import com.hiringapp.employer.controller.request.job.UpdateJobRequest
import com.hiringapp.employer.controller.response.job.JobDetailResponse
import com.hiringapp.employer.controller.response.job.JobSummaryResponse
import com.hiringapp.employer.controller.response.job.JobWorkspaceResponse
import com.hiringapp.employer.controller.response.job.SkillSearchResponse
import com.hiringapp.employer.mapper.job.EmployerJobHttpMapper
import com.hiringapp.employer.service.job.EmployerJobService
import com.hiringapp.shared.auth.AuthenticatedUserPrincipal
import com.hiringapp.shared.web.openapi.annotation.ProblemResponse
import com.hiringapp.shared.web.openapi.annotation.SuccessResponse
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springframework.context.annotation.Lazy
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import java.util.UUID

@RestController
@RequestMapping("/api/employer")
@Tag(name = "Employer Jobs", description = "Employer job workspace and job CRUD operations")
class EmployerJobController(
    @param:Lazy
    private val employerJobService: EmployerJobService,
    private val httpMapper: EmployerJobHttpMapper,
) {
    @GetMapping("/job-workspace")
    @SuccessResponse(description = "Employer job workspace overview", implementation = JobWorkspaceResponse::class)
    @EmployerJobReadProblems
    fun readJobWorkspace(
        @AuthenticationPrincipal principal: AuthenticatedUserPrincipal,
    ): ResponseEntity<JobWorkspaceResponse> {
        val workspace = employerJobService.readJobWorkspace(principal.userId)
        return ResponseEntity.ok(httpMapper.toResponse(workspace))
    }

    @GetMapping("/jobs")
    @SuccessResponse(description = "List of employer jobs", implementation = JobSummaryResponse::class)
    @EmployerJobReadProblems
    fun listJobs(
        @AuthenticationPrincipal principal: AuthenticatedUserPrincipal,
    ): ResponseEntity<List<JobSummaryResponse>> {
        val jobs = employerJobService.listJobs(principal.userId)
        return ResponseEntity.ok(jobs.map { httpMapper.toSummaryResponse(it) })
    }

    @PostMapping("/jobs")
    @SuccessResponse(description = "Job details", implementation = JobDetailResponse::class)
    @EmployerJobWriteProblems
    fun createJob(
        @AuthenticationPrincipal principal: AuthenticatedUserPrincipal,
        @Valid @RequestBody request: CreateJobRequest,
    ): ResponseEntity<JobDetailResponse> {
        val command = httpMapper.toCreateCommand(request)
        val detail = employerJobService.createJob(principal.userId, command)
        return ResponseEntity.status(HttpStatus.CREATED).body(httpMapper.toDetailResponse(detail))
    }

    @GetMapping("/jobs/{jobId}")
    @SuccessResponse(description = "Job details", implementation = JobDetailResponse::class)
    @EmployerJobReadProblems
    fun readJobDetail(
        @AuthenticationPrincipal principal: AuthenticatedUserPrincipal,
        @PathVariable jobId: UUID,
    ): ResponseEntity<JobDetailResponse> {
        val detail = employerJobService.readJobDetail(principal.userId, jobId)
        return ResponseEntity.ok(httpMapper.toDetailResponse(detail))
    }

    @PutMapping("/jobs/{jobId}")
    @SuccessResponse(description = "Job details", implementation = JobDetailResponse::class)
    @EmployerJobWriteProblems
    fun updateJob(
        @AuthenticationPrincipal principal: AuthenticatedUserPrincipal,
        @PathVariable jobId: UUID,
        @Valid @RequestBody request: UpdateJobRequest,
    ): ResponseEntity<JobDetailResponse> {
        val command = httpMapper.toUpdateCommand(request)
        val detail = employerJobService.updateJob(principal.userId, jobId, command)
        return ResponseEntity.ok(httpMapper.toDetailResponse(detail))
    }

    @PostMapping("/jobs/{jobId}/publish")
    @SuccessResponse(description = "Job details", implementation = JobDetailResponse::class)
    @EmployerJobWriteProblems
    fun publishJob(
        @AuthenticationPrincipal principal: AuthenticatedUserPrincipal,
        @PathVariable jobId: UUID,
    ): ResponseEntity<JobDetailResponse> {
        val detail = employerJobService.publishJob(principal.userId, jobId)
        return ResponseEntity.ok(httpMapper.toDetailResponse(detail))
    }

    @PostMapping("/jobs/{jobId}/close")
    @SuccessResponse(description = "Job details", implementation = JobDetailResponse::class)
    @EmployerJobWriteProblems
    fun closeJob(
        @AuthenticationPrincipal principal: AuthenticatedUserPrincipal,
        @PathVariable jobId: UUID,
    ): ResponseEntity<JobDetailResponse> {
        val detail = employerJobService.closeJob(principal.userId, jobId)
        return ResponseEntity.ok(httpMapper.toDetailResponse(detail))
    }

    @PostMapping("/jobs/{jobId}/archive")
    @SuccessResponse(description = "Job details", implementation = JobDetailResponse::class)
    @EmployerJobWriteProblems
    fun archiveJob(
        @AuthenticationPrincipal principal: AuthenticatedUserPrincipal,
        @PathVariable jobId: UUID,
    ): ResponseEntity<JobDetailResponse> {
        val detail = employerJobService.archiveJob(principal.userId, jobId)
        return ResponseEntity.ok(httpMapper.toDetailResponse(detail))
    }

    @GetMapping("/skills")
    @SuccessResponse(description = "List of skills matching the search query", implementation = SkillSearchResponse::class)
    @EmployerJobReadProblems
    fun searchSkills(
        @RequestParam q: String,
    ): ResponseEntity<List<SkillSearchResponse>> {
        val results = employerJobService.searchSkills(q)
        return ResponseEntity.ok(results.map { httpMapper.toSkillSearchResponse(it) })
    }
}

@Target(AnnotationTarget.FUNCTION)
@Retention(AnnotationRetention.RUNTIME)
@ProblemResponse(status = 400, description = "Invalid request data")
@ProblemResponse(status = 401, description = "No authenticated session")
@ProblemResponse(status = 403, description = "Authenticated user does not have the employer role or lacks access")
@ProblemResponse(status = 404, description = "Job or company not found")
private annotation class EmployerJobReadProblems

@Target(AnnotationTarget.FUNCTION)
@Retention(AnnotationRetention.RUNTIME)
@ProblemResponse(status = 400, description = "Invalid request data")
@ProblemResponse(status = 401, description = "No authenticated session")
@ProblemResponse(status = 403, description = "Authenticated user does not have the employer role or lacks access")
@ProblemResponse(status = 404, description = "Job or company not found")
@ProblemResponse(status = 409, description = "Invalid status transition or publish blocked by company verification")
private annotation class EmployerJobWriteProblems
