package com.hiringapp.employer.exception.profile

import java.util.UUID

class EmployerProfileNotFoundException(
    userId: UUID,
) : RuntimeException("Employer profile not found for user $userId.")
