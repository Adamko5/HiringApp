package com.hiringapp.employer.service.impl.profile

import com.hiringapp.employer.exception.profile.EmployerProfileNotFoundException
import com.hiringapp.employer.mapper.profile.EmployerProfileMapper
import com.hiringapp.employer.persistence.model.profile.EmployerProfileDbo
import com.hiringapp.employer.persistence.model.profile.EmployerProfileSettingsDbo
import com.hiringapp.employer.persistence.repository.profile.EmployerProfileRepository
import com.hiringapp.employer.persistence.repository.profile.EmployerProfileSettingsRepository
import com.hiringapp.employer.service.profile.EmployerProfileAccountContext
import com.hiringapp.employer.service.profile.EmployerProfileDetails
import com.hiringapp.employer.service.profile.EmployerProfileService
import com.hiringapp.employer.service.profile.UpdateEmployerProfileCommand
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

@Service
class EmployerProfileServiceImpl(
    private val employerProfileRepository: EmployerProfileRepository,
    private val employerProfileSettingsRepository: EmployerProfileSettingsRepository,
    private val employerProfileMapper: EmployerProfileMapper,
) : EmployerProfileService {
    @Transactional(readOnly = true)
    override fun readCurrentEmployerProfile(accountContext: EmployerProfileAccountContext): EmployerProfileDetails =
        employerProfileMapper.toDetails(
            accountContext = accountContext,
            profile = loadActiveProfile(accountContext.userId),
        )

    @Transactional
    override fun updateCurrentEmployerProfile(
        accountContext: EmployerProfileAccountContext,
        command: UpdateEmployerProfileCommand,
    ): EmployerProfileDetails {
        val profile = loadActiveProfile(accountContext.userId)

        profile.updateProfile(
            companyName = command.companyName,
            recruiterName = command.recruiterName,
            jobTitle = command.jobTitle,
            department = command.department,
            phone = command.phone,
            location = command.location,
        )

        syncSettings(profile = profile, command = command)

        employerProfileRepository.save(profile)

        return employerProfileMapper.toDetails(
            accountContext = accountContext,
            profile = loadActiveProfile(accountContext.userId),
        )
    }

    @Transactional
    override fun deactivateCurrentEmployerProfile(accountContext: EmployerProfileAccountContext) {
        val profile = loadActiveProfile(accountContext.userId)
        profile.deactivate()
        employerProfileRepository.save(profile)
    }

    private fun syncSettings(
        profile: EmployerProfileDbo,
        command: UpdateEmployerProfileCommand,
    ) {
        val settingsCommand = command.settings
        val settings =
            profile.settings ?: EmployerProfileSettingsDbo(
                employerProfile = profile,
                profileVisibility = settingsCommand.profileVisibility,
                discoverable = settingsCommand.discoverable,
                allowDirectMessages = settingsCommand.allowDirectMessages,
                candidateInterestAlerts = settingsCommand.candidateInterestAlerts,
                newMatchAlerts = settingsCommand.newMatchAlerts,
                weeklyDigestEnabled = settingsCommand.weeklyDigestEnabled,
                marketingEmailsEnabled = settingsCommand.marketingEmailsEnabled,
            ).also(profile::attachSettings)

        settings.updateSettings(
            profileVisibility = settingsCommand.profileVisibility,
            discoverable = settingsCommand.discoverable,
            allowDirectMessages = settingsCommand.allowDirectMessages,
            candidateInterestAlerts = settingsCommand.candidateInterestAlerts,
            newMatchAlerts = settingsCommand.newMatchAlerts,
            weeklyDigestEnabled = settingsCommand.weeklyDigestEnabled,
            marketingEmailsEnabled = settingsCommand.marketingEmailsEnabled,
        )

        employerProfileSettingsRepository.save(settings)
    }

    private fun loadActiveProfile(userId: UUID): EmployerProfileDbo =
        employerProfileRepository.findDetailedByUserIdAndDeletedAtIsNull(userId)
            ?: throw EmployerProfileNotFoundException(userId)
}
