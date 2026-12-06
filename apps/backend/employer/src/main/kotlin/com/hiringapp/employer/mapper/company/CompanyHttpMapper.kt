package com.hiringapp.employer.mapper.company

import com.hiringapp.employer.controller.request.company.CreateCompanyRequest
import com.hiringapp.employer.controller.request.company.UpdateCompanyRequest
import com.hiringapp.employer.controller.response.company.CompanyResponse
import com.hiringapp.employer.controller.response.company.InviteResponse
import com.hiringapp.employer.service.company.CompanyDetail
import com.hiringapp.employer.service.company.CreateCompanyCommand
import com.hiringapp.employer.service.company.InviteDetail
import com.hiringapp.employer.service.company.UpdateCompanyCommand
import org.springframework.stereotype.Component
import tech.mappie.api.ObjectMappie

@Component
class CompanyHttpMapper {
    fun toCommand(request: CreateCompanyRequest): CreateCompanyCommand = CreateCompanyRequestMapper.map(request)

    fun toCommand(request: UpdateCompanyRequest): UpdateCompanyCommand = UpdateCompanyRequestMapper.map(request)

    fun toResponse(detail: CompanyDetail): CompanyResponse = CompanyResponseMapper.map(detail)

    fun toInviteResponse(detail: InviteDetail): InviteResponse = InviteResponseMapper.map(detail)

    private object CreateCompanyRequestMapper : ObjectMappie<CreateCompanyRequest, CreateCompanyCommand>() {
        override fun map(from: CreateCompanyRequest): CreateCompanyCommand = mapping {}
    }

    private object UpdateCompanyRequestMapper : ObjectMappie<UpdateCompanyRequest, UpdateCompanyCommand>() {
        override fun map(from: UpdateCompanyRequest): UpdateCompanyCommand = mapping {}
    }

    private object CompanyResponseMapper : ObjectMappie<CompanyDetail, CompanyResponse>() {
        override fun map(from: CompanyDetail): CompanyResponse = mapping {}
    }

    private object InviteResponseMapper : ObjectMappie<InviteDetail, InviteResponse>() {
        override fun map(from: InviteDetail): InviteResponse = mapping {}
    }
}
