package com.hiringapp.matching.persistence.model

import java.io.Serializable
import java.util.UUID

data class SavedCandidateId(
    var employerUserId: UUID? = null,
    var jobId: UUID? = null,
    var candidateUserId: UUID? = null,
) : Serializable
