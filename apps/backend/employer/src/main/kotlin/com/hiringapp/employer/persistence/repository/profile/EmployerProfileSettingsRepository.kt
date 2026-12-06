package com.hiringapp.employer.persistence.repository.profile

import com.hiringapp.employer.persistence.model.profile.EmployerProfileSettingsDbo
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface EmployerProfileSettingsRepository : JpaRepository<EmployerProfileSettingsDbo, UUID>
