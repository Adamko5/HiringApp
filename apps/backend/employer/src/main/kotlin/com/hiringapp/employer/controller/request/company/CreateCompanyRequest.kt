package com.hiringapp.employer.controller.request.company

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

data class CreateCompanyRequest(
    @field:NotBlank
    @field:Size(max = 200)
    val companyName: String,
    @field:Size(max = 5000)
    val description: String?,
    @field:Size(max = 120)
    val website: String?,
    @field:Size(max = 120)
    val industry: String?,
    @field:Size(max = 40)
    val sizeRange: String?,
    @field:Size(max = 120)
    val location: String?,
    @field:Size(max = 2)
    val countryCode: String?,
)
