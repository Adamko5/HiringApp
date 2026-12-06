package com.hiringapp.candidate.mapper.profile

import com.hiringapp.candidate.controller.request.profile.UpdateCandidatePreviousRoleRequest
import com.hiringapp.candidate.controller.request.profile.UpdateCandidateProfileRequest
import com.hiringapp.candidate.controller.request.profile.UpdateCandidateProfileSettingsRequest
import com.hiringapp.candidate.controller.response.profile.CandidateAccountResponse
import com.hiringapp.candidate.controller.response.profile.CandidatePreviousRoleResponse
import com.hiringapp.candidate.controller.response.profile.CandidateProfileResponse
import com.hiringapp.candidate.controller.response.profile.CandidateProfileSettingsResponse
import com.hiringapp.candidate.controller.response.profile.CandidateProfileSnapshotResponse
import com.hiringapp.candidate.controller.response.profile.CandidateSkillResponse
import com.hiringapp.candidate.service.profile.CandidatePreviousRoleDetails
import com.hiringapp.candidate.service.profile.CandidateProfileAccountContext
import com.hiringapp.candidate.service.profile.CandidateProfileAccountDetails
import com.hiringapp.candidate.service.profile.CandidateProfileDetails
import com.hiringapp.candidate.service.profile.CandidateProfileSettingsDetails
import com.hiringapp.candidate.service.profile.CandidateProfileSnapshot
import com.hiringapp.candidate.service.profile.CandidateSkillDetails
import com.hiringapp.candidate.service.profile.UpdateCandidatePreviousRoleCommand
import com.hiringapp.candidate.service.profile.UpdateCandidateProfileCommand
import com.hiringapp.candidate.service.profile.UpdateCandidateProfileSettingsCommand
import com.hiringapp.shared.auth.AuthenticatedUserPrincipal
import org.springframework.stereotype.Component
import tech.mappie.api.ObjectMappie

@Component
class CandidateProfileHttpMapper {
    fun toAccountContext(principal: AuthenticatedUserPrincipal): CandidateProfileAccountContext = AccountContextMapper.map(principal)

    fun toCommand(request: UpdateCandidateProfileRequest): UpdateCandidateProfileCommand = UpdateProfileRequestMapper.map(request)

    fun toResponse(details: CandidateProfileDetails): CandidateProfileResponse = ProfileResponseMapper.map(details)

    private object AccountContextMapper : ObjectMappie<AuthenticatedUserPrincipal, CandidateProfileAccountContext>() {
        override fun map(from: AuthenticatedUserPrincipal): CandidateProfileAccountContext = mapping {}
    }

    private object UpdateProfileRequestMapper : ObjectMappie<UpdateCandidateProfileRequest, UpdateCandidateProfileCommand>() {
        override fun map(from: UpdateCandidateProfileRequest): UpdateCandidateProfileCommand =
            mapping {
                to::previousRoles fromExpression { request ->
                    request.previousRoles.mapIndexed { index, previousRole ->
                        PreviousRoleRequestMapper.map(previousRole).copy(sortOrder = previousRole.sortOrder ?: index)
                    }
                }
            }
    }

    private object SettingsRequestMapper :
        ObjectMappie<UpdateCandidateProfileSettingsRequest, UpdateCandidateProfileSettingsCommand>() {
        override fun map(from: UpdateCandidateProfileSettingsRequest): UpdateCandidateProfileSettingsCommand = mapping {}
    }

    private object PreviousRoleRequestMapper :
        ObjectMappie<UpdateCandidatePreviousRoleRequest, UpdateCandidatePreviousRoleCommand>() {
        override fun map(from: UpdateCandidatePreviousRoleRequest): UpdateCandidatePreviousRoleCommand = mapping {}
    }

    private object ProfileResponseMapper : ObjectMappie<CandidateProfileDetails, CandidateProfileResponse>() {
        override fun map(from: CandidateProfileDetails): CandidateProfileResponse = mapping {}
    }

    private object AccountResponseMapper : ObjectMappie<CandidateProfileAccountDetails, CandidateAccountResponse>() {
        override fun map(from: CandidateProfileAccountDetails): CandidateAccountResponse =
            mapping {
                to::roles fromProperty CandidateProfileAccountDetails::roles transform { roles ->
                    roles.map { role -> role.name }.sorted()
                }
            }
    }

    private object SnapshotResponseMapper : ObjectMappie<CandidateProfileSnapshot, CandidateProfileSnapshotResponse>() {
        override fun map(from: CandidateProfileSnapshot): CandidateProfileSnapshotResponse = mapping {}
    }

    private object SettingsResponseMapper :
        ObjectMappie<CandidateProfileSettingsDetails, CandidateProfileSettingsResponse>() {
        override fun map(from: CandidateProfileSettingsDetails): CandidateProfileSettingsResponse = mapping {}
    }

    private object SkillResponseMapper : ObjectMappie<CandidateSkillDetails, CandidateSkillResponse>() {
        override fun map(from: CandidateSkillDetails): CandidateSkillResponse = mapping {}
    }

    private object PreviousRoleResponseMapper :
        ObjectMappie<CandidatePreviousRoleDetails, CandidatePreviousRoleResponse>() {
        override fun map(from: CandidatePreviousRoleDetails): CandidatePreviousRoleResponse = mapping {}
    }
}
