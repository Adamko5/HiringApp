package com.hiringapp.employer.controller.request.job

import jakarta.validation.Valid
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Size
import java.time.LocalDate
import java.util.UUID

data class CreateJobRequest(
    @field:NotNull
    val companyId: UUID,
    @field:NotBlank
    @field:Size(max = 200)
    val title: String,
    @field:NotBlank
    val description: String,
    val requirements: String? = null,
    val responsibilities: String? = null,
    @field:NotBlank
    val employmentType: String,
    val location: String? = null,
    val countryCode: String? = null,
    val remoteAllowed: Boolean = false,
    val salaryCurrency: String? = null,
    val salaryMin: Int? = null,
    val salaryMax: Int? = null,
    val salaryPeriod: String? = null,
    val expiresAt: LocalDate? = null,
    @field:Valid
    val skills: List<JobSkillRequest> = emptyList(),
)

data class UpdateJobRequest(
    @field:NotBlank
    @field:Size(max = 200)
    val title: String,
    @field:NotBlank
    val description: String,
    val requirements: String? = null,
    val responsibilities: String? = null,
    @field:NotBlank
    val employmentType: String,
    val location: String? = null,
    val countryCode: String? = null,
    val remoteAllowed: Boolean = false,
    val salaryCurrency: String? = null,
    val salaryMin: Int? = null,
    val salaryMax: Int? = null,
    val salaryPeriod: String? = null,
    val expiresAt: LocalDate? = null,
    @field:Valid
    val skills: List<JobSkillRequest> = emptyList(),
)

data class JobSkillRequest(
    @field:NotNull
    val skillId: UUID,
    @field:NotBlank
    val requirementLevel: String,
)
