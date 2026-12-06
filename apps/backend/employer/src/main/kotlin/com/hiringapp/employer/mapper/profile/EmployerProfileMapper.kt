package com.hiringapp.employer.mapper.profile

import com.hiringapp.employer.persistence.model.profile.EmployerProfileDbo
import com.hiringapp.employer.persistence.model.profile.EmployerProfileVisibility
import com.hiringapp.employer.service.profile.EmployerProfileAccountContext
import com.hiringapp.employer.service.profile.EmployerProfileAccountDetails
import com.hiringapp.employer.service.profile.EmployerProfileDetails
import com.hiringapp.employer.service.profile.EmployerProfileSettingsDetails
import com.hiringapp.employer.service.profile.EmployerProfileSnapshot
import org.springframework.stereotype.Component

@Component
class EmployerProfileMapper {
    fun toDetails(
        accountContext: EmployerProfileAccountContext,
        profile: EmployerProfileDbo,
    ): EmployerProfileDetails =
        EmployerProfileDetails(
            account =
                EmployerProfileAccountDetails(
                    userId = accountContext.userId,
                    email = accountContext.email,
                    displayName = accountContext.displayName,
                    roles = accountContext.roles,
                ),
            profile =
                EmployerProfileSnapshot(
                    companyName = profile.companyName,
                    recruiterName = profile.recruiterName,
                    jobTitle = profile.jobTitle,
                    department = profile.department,
                    phone = profile.phone,
                    location = profile.location,
                    settings =
                        profile.settings?.let { settings ->
                            EmployerProfileSettingsDetails(
                                profileVisibility = settings.profileVisibility,
                                discoverable = settings.discoverable,
                                allowDirectMessages = settings.allowDirectMessages,
                                candidateInterestAlerts = settings.candidateInterestAlerts,
                                newMatchAlerts = settings.newMatchAlerts,
                                weeklyDigestEnabled = settings.weeklyDigestEnabled,
                                marketingEmailsEnabled = settings.marketingEmailsEnabled,
                            )
                        } ?: EmployerProfileSettingsDetails(
                            profileVisibility = EmployerProfileVisibility.PRIVATE,
                            discoverable = false,
                            allowDirectMessages = false,
                            candidateInterestAlerts = false,
                            newMatchAlerts = false,
                            weeklyDigestEnabled = false,
                            marketingEmailsEnabled = false,
                        ),
                    createdAt = profile.createdAt,
                    updatedAt = profile.updatedAt,
                ),
        )
}
