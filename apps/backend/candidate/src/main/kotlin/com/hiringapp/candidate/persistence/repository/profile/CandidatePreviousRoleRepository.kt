package com.hiringapp.candidate.persistence.repository.profile

import com.hiringapp.candidate.persistence.model.profile.CandidatePreviousRoleDbo
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface CandidatePreviousRoleRepository : JpaRepository<CandidatePreviousRoleDbo, UUID>
