package com.hiringapp.candidate.exception.profile

import java.util.UUID

class CandidatePreviousRoleNotFoundException(
    previousRoleId: UUID,
) : RuntimeException("Candidate previous role '$previousRoleId' does not belong to the current candidate profile.")
