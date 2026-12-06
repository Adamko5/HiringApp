package com.hiringapp.candidate.service.profile

interface CandidateProfileService {
    fun readCurrentCandidateProfile(accountContext: CandidateProfileAccountContext): CandidateProfileDetails

    fun updateCurrentCandidateProfile(
        accountContext: CandidateProfileAccountContext,
        command: UpdateCandidateProfileCommand,
    ): CandidateProfileDetails

    fun deactivateCurrentCandidateProfile(accountContext: CandidateProfileAccountContext)
}
