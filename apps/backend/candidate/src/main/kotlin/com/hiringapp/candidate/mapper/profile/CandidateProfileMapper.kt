package com.hiringapp.candidate.mapper.profile

import com.hiringapp.candidate.persistence.model.profile.CandidateProfileDbo
import com.hiringapp.candidate.persistence.model.profile.CandidateProfileVisibility
import com.hiringapp.candidate.service.profile.CandidatePreviousRoleDetails
import com.hiringapp.candidate.service.profile.CandidateProfileAccountContext
import com.hiringapp.candidate.service.profile.CandidateProfileAccountDetails
import com.hiringapp.candidate.service.profile.CandidateProfileDetails
import com.hiringapp.candidate.service.profile.CandidateProfileSettingsDetails
import com.hiringapp.candidate.service.profile.CandidateProfileSnapshot
import com.hiringapp.candidate.service.profile.CandidateSkillDetails
import org.springframework.stereotype.Component

@Component
class CandidateProfileMapper {
    fun toDetails(
        accountContext: CandidateProfileAccountContext,
        profile: CandidateProfileDbo,
    ): CandidateProfileDetails =
        CandidateProfileDetails(
            account =
                CandidateProfileAccountDetails(
                    userId = accountContext.userId,
                    email = accountContext.email,
                    displayName = accountContext.displayName,
                    roles = accountContext.roles,
                ),
            profile =
                CandidateProfileSnapshot(
                    fullName = profile.fullName,
                    headline = profile.headline,
                    summary = profile.summary,
                    city = profile.city,
                    countryCode = profile.countryCode,
                    primaryRoleTitle = profile.primaryRoleTitle,
                    yearsOfExperience = profile.yearsOfExperience,
                    photoFileId = profile.photoFileId,
                    cvFileId = profile.cvFileId,
                    availabilityStatus = profile.availabilityStatus,
                    settings =
                        profile.settings?.let { settings ->
                            CandidateProfileSettingsDetails(
                                anonymous = settings.anonymous,
                                profileVisibility = settings.profileVisibility,
                                discoverable = settings.discoverable,
                                allowDirectMessages = settings.allowDirectMessages,
                                jobAlertsEnabled = settings.jobAlertsEnabled,
                                weeklySummaryEnabled = settings.weeklySummaryEnabled,
                                marketingEmailsEnabled = settings.marketingEmailsEnabled,
                            )
                        } ?: CandidateProfileSettingsDetails(
                            anonymous = false,
                            profileVisibility = CandidateProfileVisibility.PRIVATE,
                            discoverable = false,
                            allowDirectMessages = false,
                            jobAlertsEnabled = false,
                            weeklySummaryEnabled = false,
                            marketingEmailsEnabled = false,
                        ),
                    skills =
                        profile.skillLinks
                            .asSequence()
                            .map { link ->
                                CandidateSkillDetails(
                                    id = link.skill.id,
                                    name = link.skill.name,
                                )
                            }.sortedBy(CandidateSkillDetails::name)
                            .toList(),
                    previousRoles =
                        profile.previousRoles
                            .asSequence()
                            .map { previousRole ->
                                CandidatePreviousRoleDetails(
                                    id = previousRole.id,
                                    companyName = previousRole.companyName,
                                    jobTitle = previousRole.jobTitle,
                                    employmentType = previousRole.employmentType,
                                    startDate = previousRole.startDate,
                                    endDate = previousRole.endDate,
                                    description = previousRole.description,
                                    sortOrder = previousRole.sortOrder,
                                    skills =
                                        previousRole.skillLinks
                                            .asSequence()
                                            .map { link ->
                                                CandidateSkillDetails(
                                                    id = link.skill.id,
                                                    name = link.skill.name,
                                                )
                                            }.sortedBy(CandidateSkillDetails::name)
                                            .toList(),
                                )
                            }.sortedBy(CandidatePreviousRoleDetails::sortOrder)
                            .toList(),
                    createdAt = profile.createdAt,
                    updatedAt = profile.updatedAt,
                ),
        )
}
