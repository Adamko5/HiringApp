package com.hiringapp.candidate.service.impl.profile

import com.hiringapp.candidate.persistence.model.profile.CandidateAvailabilityStatus
import com.hiringapp.candidate.persistence.model.profile.CandidateProfileDbo
import com.hiringapp.candidate.persistence.model.profile.CandidateProfileSettingsDbo
import com.hiringapp.candidate.persistence.model.profile.CandidateProfileVisibility
import com.hiringapp.candidate.persistence.repository.profile.CandidateProfileRepository
import com.hiringapp.candidate.service.profile.CandidateProfileInitializationService
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

@Service
class CandidateProfileInitializationServiceImpl(
    private val candidateProfileRepository: CandidateProfileRepository,
) : CandidateProfileInitializationService {
    @Transactional
    override fun initializeProfile(
        userId: UUID,
        displayName: String,
    ) {
        val profile =
            CandidateProfileDbo(
                userId = userId,
                fullName = displayName,
                availabilityStatus = CandidateAvailabilityStatus.OPEN_TO_OFFERS,
            )

        val settings =
            CandidateProfileSettingsDbo(
                candidateProfile = profile,
                profileVisibility = CandidateProfileVisibility.PUBLIC,
                anonymous = false,
                discoverable = true,
                allowDirectMessages = true,
                jobAlertsEnabled = true,
                weeklySummaryEnabled = true,
                marketingEmailsEnabled = false,
            )

        profile.attachSettings(settings)
        candidateProfileRepository.save(profile)
    }
}
