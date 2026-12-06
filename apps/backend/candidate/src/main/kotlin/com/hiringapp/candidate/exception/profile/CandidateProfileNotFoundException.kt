package com.hiringapp.candidate.exception.profile

import java.util.UUID

class CandidateProfileNotFoundException(
    userId: UUID,
) : RuntimeException("Candidate profile was not found for user '$userId'.")
