package com.hiringapp.candidate.persistence.repository.profile

import com.hiringapp.candidate.persistence.model.profile.CandidateSkillDbo
import com.hiringapp.candidate.persistence.model.profile.CandidateSkillId
import org.springframework.data.jpa.repository.JpaRepository

interface CandidateSkillRepository : JpaRepository<CandidateSkillDbo, CandidateSkillId>
