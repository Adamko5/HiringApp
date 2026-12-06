package com.hiringapp.employer.service.profile

interface EmployerProfileService {
    fun readCurrentEmployerProfile(accountContext: EmployerProfileAccountContext): EmployerProfileDetails

    fun updateCurrentEmployerProfile(
        accountContext: EmployerProfileAccountContext,
        command: UpdateEmployerProfileCommand,
    ): EmployerProfileDetails

    fun deactivateCurrentEmployerProfile(accountContext: EmployerProfileAccountContext)
}
