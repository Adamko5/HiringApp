package com.hiringapp.employer.service.impl.profile

import com.hiringapp.employer.persistence.model.profile.EmployerProfileDbo
import com.hiringapp.employer.persistence.model.profile.EmployerProfileSettingsDbo
import com.hiringapp.employer.persistence.model.profile.EmployerProfileVisibility
import com.hiringapp.employer.persistence.repository.profile.EmployerProfileRepository
import com.hiringapp.employer.service.profile.EmployerProfileInitializationService
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

@Service
class EmployerProfileInitializationServiceImpl(
    private val employerProfileRepository: EmployerProfileRepository,
) : EmployerProfileInitializationService {
    @Transactional
    override fun initializeProfile(
        userId: UUID,
        displayName: String,
    ) {
        val profile =
            EmployerProfileDbo(
                userId = userId,
                companyName = "", // Will be set during company setup wizard
                recruiterName = displayName,
            )

        val settings =
            EmployerProfileSettingsDbo(
                employerProfile = profile,
                profileVisibility = EmployerProfileVisibility.PUBLIC,
                discoverable = true,
                allowDirectMessages = true,
                candidateInterestAlerts = true,
                newMatchAlerts = true,
                weeklyDigestEnabled = true,
                marketingEmailsEnabled = false,
            )

        profile.attachSettings(settings)
        employerProfileRepository.save(profile)
    }
}
