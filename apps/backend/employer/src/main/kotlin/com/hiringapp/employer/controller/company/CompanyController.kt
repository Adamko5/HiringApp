package com.hiringapp.employer.controller.company

import com.hiringapp.employer.controller.request.company.AcceptInviteRequest
import com.hiringapp.employer.controller.request.company.CreateCompanyRequest
import com.hiringapp.employer.controller.request.company.InviteEmployerRequest
import com.hiringapp.employer.controller.request.company.UpdateCompanyRequest
import com.hiringapp.employer.controller.response.company.CompanyResponse
import com.hiringapp.employer.controller.response.company.InviteResponse
import com.hiringapp.employer.mapper.company.CompanyHttpMapper
import com.hiringapp.employer.service.company.CompanyService
import com.hiringapp.shared.auth.AuthenticatedUserPrincipal
import jakarta.validation.Valid
import org.springframework.context.annotation.Lazy
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.util.UUID

@RestController
@RequestMapping("/api/employer")
class CompanyController(
    @param:Lazy
    private val companyService: CompanyService,
    private val companyHttpMapper: CompanyHttpMapper,
) {
    @PostMapping("/companies")
    fun createCompany(
        @AuthenticationPrincipal principal: AuthenticatedUserPrincipal,
        @Valid @RequestBody
        request: CreateCompanyRequest,
    ): CompanyResponse =
        companyService
            .createCompany(principal.userId, companyHttpMapper.toCommand(request))
            .let(companyHttpMapper::toResponse)

    @GetMapping("/companies/current")
    fun getCurrentCompany(
        @AuthenticationPrincipal principal: AuthenticatedUserPrincipal,
    ): ResponseEntity<CompanyResponse> {
        val company = companyService.getCurrentCompany(principal.userId) ?: return ResponseEntity.noContent().build()
        return ResponseEntity.ok(companyHttpMapper.toResponse(company))
    }

    @PutMapping("/companies/current")
    fun updateCompany(
        @AuthenticationPrincipal principal: AuthenticatedUserPrincipal,
        @Valid @RequestBody
        request: UpdateCompanyRequest,
    ): CompanyResponse =
        companyService
            .updateCompany(principal.userId, companyHttpMapper.toCommand(request))
            .let(companyHttpMapper::toResponse)

    @PostMapping("/companies/{companyId}/invites")
    fun inviteEmployer(
        @AuthenticationPrincipal principal: AuthenticatedUserPrincipal,
        @PathVariable companyId: UUID,
        @Valid @RequestBody
        request: InviteEmployerRequest,
    ): InviteResponse =
        companyService
            .inviteEmployer(companyId, principal.userId, principal.email, request.email)
            .let(companyHttpMapper::toInviteResponse)

    @PostMapping("/invites/accept")
    fun acceptInvite(
        @AuthenticationPrincipal principal: AuthenticatedUserPrincipal,
        @Valid @RequestBody
        request: AcceptInviteRequest,
    ): CompanyResponse =
        companyService
            .acceptInvite(principal.userId, principal.email, request.token)
            .let(companyHttpMapper::toResponse)

    @GetMapping("/companies/{companyId}/invites")
    fun listPendingInvites(
        @AuthenticationPrincipal principal: AuthenticatedUserPrincipal,
        @PathVariable companyId: UUID,
    ): List<InviteResponse> =
        companyService
            .listPendingInvites(companyId, principal.userId)
            .map(companyHttpMapper::toInviteResponse)

    @DeleteMapping("/companies/{companyId}/invites/{inviteId}")
    fun cancelInvite(
        @AuthenticationPrincipal principal: AuthenticatedUserPrincipal,
        @PathVariable companyId: UUID,
        @PathVariable inviteId: UUID,
    ): ResponseEntity<Void> {
        companyService.cancelInvite(companyId, principal.userId, inviteId)
        return ResponseEntity.noContent().build()
    }
}
