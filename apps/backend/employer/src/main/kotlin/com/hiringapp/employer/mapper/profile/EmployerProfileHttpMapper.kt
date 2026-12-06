package com.hiringapp.employer.mapper.profile

import com.hiringapp.employer.controller.request.profile.UpdateEmployerProfileRequest
import com.hiringapp.employer.controller.request.profile.UpdateEmployerProfileSettingsRequest
import com.hiringapp.employer.controller.response.profile.EmployerAccountResponse
import com.hiringapp.employer.controller.response.profile.EmployerProfileResponse
import com.hiringapp.employer.controller.response.profile.EmployerProfileSettingsResponse
import com.hiringapp.employer.controller.response.profile.EmployerProfileSnapshotResponse
import com.hiringapp.employer.service.profile.EmployerProfileAccountContext
import com.hiringapp.employer.service.profile.EmployerProfileAccountDetails
import com.hiringapp.employer.service.profile.EmployerProfileDetails
import com.hiringapp.employer.service.profile.EmployerProfileSettingsDetails
import com.hiringapp.employer.service.profile.EmployerProfileSnapshot
import com.hiringapp.employer.service.profile.UpdateEmployerProfileCommand
import com.hiringapp.employer.service.profile.UpdateEmployerProfileSettingsCommand
import com.hiringapp.shared.auth.AuthenticatedUserPrincipal
import org.springframework.stereotype.Component
import tech.mappie.api.ObjectMappie

@Component
class EmployerProfileHttpMapper {
    fun toAccountContext(principal: AuthenticatedUserPrincipal): EmployerProfileAccountContext = AccountContextMapper.map(principal)

    fun toCommand(request: UpdateEmployerProfileRequest): UpdateEmployerProfileCommand = UpdateProfileRequestMapper.map(request)

    fun toResponse(details: EmployerProfileDetails): EmployerProfileResponse = ProfileResponseMapper.map(details)

    private object AccountContextMapper : ObjectMappie<AuthenticatedUserPrincipal, EmployerProfileAccountContext>() {
        override fun map(from: AuthenticatedUserPrincipal): EmployerProfileAccountContext = mapping {}
    }

    private object UpdateProfileRequestMapper : ObjectMappie<UpdateEmployerProfileRequest, UpdateEmployerProfileCommand>() {
        override fun map(from: UpdateEmployerProfileRequest): UpdateEmployerProfileCommand = mapping {}
    }

    private object SettingsRequestMapper :
        ObjectMappie<UpdateEmployerProfileSettingsRequest, UpdateEmployerProfileSettingsCommand>() {
        override fun map(from: UpdateEmployerProfileSettingsRequest): UpdateEmployerProfileSettingsCommand = mapping {}
    }

    private object ProfileResponseMapper : ObjectMappie<EmployerProfileDetails, EmployerProfileResponse>() {
        override fun map(from: EmployerProfileDetails): EmployerProfileResponse = mapping {}
    }

    private object AccountResponseMapper : ObjectMappie<EmployerProfileAccountDetails, EmployerAccountResponse>() {
        override fun map(from: EmployerProfileAccountDetails): EmployerAccountResponse =
            mapping {
                to::roles fromProperty EmployerProfileAccountDetails::roles transform { roles ->
                    roles.map { role -> role.name }.sorted()
                }
            }
    }

    private object SnapshotResponseMapper : ObjectMappie<EmployerProfileSnapshot, EmployerProfileSnapshotResponse>() {
        override fun map(from: EmployerProfileSnapshot): EmployerProfileSnapshotResponse = mapping {}
    }

    private object SettingsResponseMapper :
        ObjectMappie<EmployerProfileSettingsDetails, EmployerProfileSettingsResponse>() {
        override fun map(from: EmployerProfileSettingsDetails): EmployerProfileSettingsResponse = mapping {}
    }
}
