package com.hiringapp.candidate.mapper.profile

import com.hiringapp.candidate.controller.response.internal.CandidateDiscoveryPreviousRoleResponse
import com.hiringapp.candidate.controller.response.internal.CandidateDiscoveryProfileResponse
import com.hiringapp.candidate.controller.response.internal.CandidateDiscoverySkillResponse
import com.hiringapp.candidate.persistence.model.profile.CandidateProfileDbo
import org.springframework.stereotype.Component

@Component
class CandidateDiscoveryMapper {
    fun toResponse(profile: CandidateProfileDbo): CandidateDiscoveryProfileResponse {
        val settings = profile.settings
        val anonymous = settings?.anonymous ?: true
        val visibility = settings?.profileVisibility?.name ?: "PRIVATE"
        val skills =
            profile.skillLinks
                .map { CandidateDiscoverySkillResponse(skillId = it.skill.id, name = it.skill.name) }
                .sortedBy { it.name.lowercase() }

        return CandidateDiscoveryProfileResponse(
            candidateUserId = profile.userId,
            identityMode = if (anonymous) "ANONYMOUS" else "NAMED",
            displayLabel = if (anonymous) "Anonymous candidate" else profile.fullName,
            headline = profile.headline,
            summary = profile.summary,
            city = profile.city,
            countryCode = profile.countryCode,
            primaryRoleTitle = profile.primaryRoleTitle,
            yearsOfExperience = profile.yearsOfExperience,
            availabilityStatus = profile.availabilityStatus.name,
            profileVisibility = visibility,
            skills = skills,
            previousRoles =
                profile.previousRoles
                    .map { role ->
                        CandidateDiscoveryPreviousRoleResponse(
                            id = role.id,
                            companyName = if (anonymous) null else role.companyName,
                            jobTitle = role.jobTitle,
                            employmentType = role.employmentType.name,
                            startDate = role.startDate,
                            endDate = role.endDate,
                            description = role.description,
                            skills =
                                role.skillLinks
                                    .map { CandidateDiscoverySkillResponse(skillId = it.skill.id, name = it.skill.name) }
                                    .sortedBy { it.name.lowercase() },
                        )
                    }.sortedBy { it.startDate }
                    .reversed(),
            hasPhoto = !anonymous && profile.photoFileId != null,
            hasCv = profile.cvFileId != null,
            completenessScore = completenessScore(profile, skills.size),
            updatedAt = profile.updatedAt,
        )
    }

    private fun completenessScore(
        profile: CandidateProfileDbo,
        skillCount: Int,
    ): Int {
        val checks =
            listOf(
                profile.headline != null,
                profile.summary != null,
                profile.city != null || profile.countryCode != null,
                profile.primaryRoleTitle != null,
                profile.yearsOfExperience != null,
                skillCount > 0,
                profile.previousRoles.isNotEmpty(),
                profile.cvFileId != null,
            )
        return ((checks.count { it }.toDouble() / checks.size) * 100).toInt()
    }
}
