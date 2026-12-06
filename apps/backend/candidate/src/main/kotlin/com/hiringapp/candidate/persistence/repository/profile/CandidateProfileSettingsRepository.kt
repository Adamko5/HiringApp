package com.hiringapp.candidate.persistence.repository.profile

import com.hiringapp.candidate.persistence.model.profile.CandidateProfileSettingsDbo
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface CandidateProfileSettingsRepository : JpaRepository<CandidateProfileSettingsDbo, UUID>
