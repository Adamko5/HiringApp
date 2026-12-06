package com.hiringapp.candidate.service.profile

import java.util.UUID

interface CandidateProfileInitializationService {
    /**
     * Creates a default candidate profile for a newly registered user.
     *
     * @param userId     the auth service user id that will own the profile
     * @param displayName the user's display name, used as the initial full name
     * @throws org.springframework.dao.DataIntegrityViolationException if a profile for the given [userId] already exists
     */
    fun initializeProfile(
        userId: UUID,
        displayName: String,
    )
}
