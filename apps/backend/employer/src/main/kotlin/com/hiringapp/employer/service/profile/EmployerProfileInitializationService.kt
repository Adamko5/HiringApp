package com.hiringapp.employer.service.profile

import java.util.UUID

interface EmployerProfileInitializationService {
    /**
     * Creates a default employer profile for a newly registered user.
     *
     * @param userId      the auth service user id that will own the profile
     * @param displayName the user's display name, used as the initial company and recruiter name
     * @throws org.springframework.dao.DataIntegrityViolationException if a profile for the given [userId] already exists
     */
    fun initializeProfile(
        userId: UUID,
        displayName: String,
    )
}
