package com.hiringapp.candidate.service.impl.profile

import com.hiringapp.candidate.exception.profile.CandidatePreviousRoleNotFoundException
import com.hiringapp.candidate.exception.profile.CandidateProfileNotFoundException
import com.hiringapp.candidate.exception.profile.UnknownSkillException
import com.hiringapp.candidate.mapper.profile.CandidateProfileMapper
import com.hiringapp.candidate.persistence.model.profile.CandidatePreviousRoleDbo
import com.hiringapp.candidate.persistence.model.profile.CandidatePreviousRoleSkillDbo
import com.hiringapp.candidate.persistence.model.profile.CandidateProfileDbo
import com.hiringapp.candidate.persistence.model.profile.CandidateProfileSettingsDbo
import com.hiringapp.candidate.persistence.model.profile.CandidateSkillDbo
import com.hiringapp.candidate.persistence.model.skill.SkillDbo
import com.hiringapp.candidate.persistence.repository.profile.CandidatePreviousRoleRepository
import com.hiringapp.candidate.persistence.repository.profile.CandidatePreviousRoleSkillRepository
import com.hiringapp.candidate.persistence.repository.profile.CandidateProfileRepository
import com.hiringapp.candidate.persistence.repository.profile.CandidateProfileSettingsRepository
import com.hiringapp.candidate.persistence.repository.profile.CandidateSkillRepository
import com.hiringapp.candidate.persistence.repository.skill.SkillRepository
import com.hiringapp.candidate.service.profile.CandidateProfileAccountContext
import com.hiringapp.candidate.service.profile.CandidateProfileDetails
import com.hiringapp.candidate.service.profile.CandidateProfileService
import com.hiringapp.candidate.service.profile.UpdateCandidatePreviousRoleCommand
import com.hiringapp.candidate.service.profile.UpdateCandidateProfileCommand
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

@Service
class CandidateProfileServiceImpl(
    private val candidateProfileRepository: CandidateProfileRepository,
    private val candidateProfileSettingsRepository: CandidateProfileSettingsRepository,
    private val candidatePreviousRoleRepository: CandidatePreviousRoleRepository,
    private val candidateSkillRepository: CandidateSkillRepository,
    private val candidatePreviousRoleSkillRepository: CandidatePreviousRoleSkillRepository,
    private val skillRepository: SkillRepository,
    private val candidateProfileMapper: CandidateProfileMapper,
) : CandidateProfileService {
    private val log = LoggerFactory.getLogger(javaClass)

    @Transactional(readOnly = true)
    override fun readCurrentCandidateProfile(accountContext: CandidateProfileAccountContext): CandidateProfileDetails {
        log.info("Reading candidate profile for userId={}", accountContext.userId)
        return candidateProfileMapper.toDetails(
            accountContext = accountContext,
            profile = loadActiveProfile(accountContext.userId),
        )
    }

    @Transactional
    override fun updateCurrentCandidateProfile(
        accountContext: CandidateProfileAccountContext,
        command: UpdateCandidateProfileCommand,
    ): CandidateProfileDetails {
        val profile = loadActiveProfile(accountContext.userId)
        val requestedSkillIds =
            buildSet {
                addAll(command.skillIds)
                command.previousRoles.forEach { previousRole ->
                    addAll(previousRole.skillIds)
                }
            }
        val skillsById = loadSkillsById(requestedSkillIds)

        profile.updateProfile(
            fullName = command.fullName,
            headline = command.headline,
            summary = command.summary,
            city = command.city,
            countryCode = command.countryCode,
            primaryRoleTitle = command.primaryRoleTitle,
            yearsOfExperience = command.yearsOfExperience,
            photoFileId = command.photoFileId,
            cvFileId = command.cvFileId,
            availabilityStatus = command.availabilityStatus,
        )

        syncSettings(profile = profile, command = command)
        syncCandidateSkills(profile = profile, requestedSkillIds = command.skillIds, skillsById = skillsById)
        syncPreviousRoles(profile = profile, commands = command.previousRoles, skillsById = skillsById)

        candidateProfileRepository.save(profile)

        return candidateProfileMapper.toDetails(
            accountContext = accountContext,
            profile = loadActiveProfile(accountContext.userId),
        )
    }

    @Transactional
    override fun deactivateCurrentCandidateProfile(accountContext: CandidateProfileAccountContext) {
        val profile = loadActiveProfile(accountContext.userId)
        profile.deactivate()
        candidateProfileRepository.save(profile)
    }

    private fun syncSettings(
        profile: CandidateProfileDbo,
        command: UpdateCandidateProfileCommand,
    ) {
        val settingsCommand = command.settings
        val settings =
            profile.settings ?: CandidateProfileSettingsDbo(
                candidateProfile = profile,
                profileVisibility = settingsCommand.profileVisibility,
                anonymous = settingsCommand.anonymous,
                discoverable = settingsCommand.discoverable,
                allowDirectMessages = settingsCommand.allowDirectMessages,
                jobAlertsEnabled = settingsCommand.jobAlertsEnabled,
                weeklySummaryEnabled = settingsCommand.weeklySummaryEnabled,
                marketingEmailsEnabled = settingsCommand.marketingEmailsEnabled,
            ).also(profile::attachSettings)

        settings.updateSettings(
            anonymous = settingsCommand.anonymous,
            profileVisibility = settingsCommand.profileVisibility,
            discoverable = settingsCommand.discoverable,
            allowDirectMessages = settingsCommand.allowDirectMessages,
            jobAlertsEnabled = settingsCommand.jobAlertsEnabled,
            weeklySummaryEnabled = settingsCommand.weeklySummaryEnabled,
            marketingEmailsEnabled = settingsCommand.marketingEmailsEnabled,
        )

        candidateProfileSettingsRepository.save(settings)
    }

    private fun syncCandidateSkills(
        profile: CandidateProfileDbo,
        requestedSkillIds: List<UUID>,
        skillsById: Map<UUID, SkillDbo>,
    ) {
        val requestedIds = requestedSkillIds.distinct().toSet()
        val existingLinksBySkillId = profile.skillLinks.associateBy { it.skill.id }

        val linksToRemove =
            existingLinksBySkillId
                .filterKeys { skillId -> skillId !in requestedIds }
                .values
                .toList()
        if (linksToRemove.isNotEmpty()) {
            candidateSkillRepository.deleteAll(linksToRemove)
        }

        val newLinks =
            requestedIds
                .filter { skillId -> skillId !in existingLinksBySkillId }
                .map { skillId ->
                    CandidateSkillDbo(
                        candidateProfile = profile,
                        skill = skillsById.getValue(skillId),
                    )
                }
        if (newLinks.isNotEmpty()) {
            candidateSkillRepository.saveAll(newLinks)
        }
    }

    private fun syncPreviousRoles(
        profile: CandidateProfileDbo,
        commands: List<UpdateCandidatePreviousRoleCommand>,
        skillsById: Map<UUID, SkillDbo>,
    ) {
        val existingRolesById = profile.previousRoles.associateBy(CandidatePreviousRoleDbo::id).toMutableMap()

        commands.forEachIndexed { index, command ->
            val previousRole =
                when (val roleId = command.id) {
                    null -> {
                        val newRole =
                            CandidatePreviousRoleDbo(
                                id = UUID.randomUUID(),
                                candidateProfile = profile,
                                companyName = command.companyName,
                                jobTitle = command.jobTitle,
                                employmentType = command.employmentType,
                                startDate = command.startDate,
                                endDate = command.endDate,
                                description = command.description,
                                sortOrder = command.sortOrder ?: index,
                            )
                        candidatePreviousRoleRepository.save(newRole)
                    }

                    else -> {
                        val existingRole = existingRolesById.remove(roleId) ?: throw CandidatePreviousRoleNotFoundException(roleId)
                        existingRole.updateRole(
                            companyName = command.companyName,
                            jobTitle = command.jobTitle,
                            employmentType = command.employmentType,
                            startDate = command.startDate,
                            endDate = command.endDate,
                            description = command.description,
                            sortOrder = command.sortOrder ?: index,
                        )
                        existingRole
                    }
                }

            syncPreviousRoleSkills(previousRole = previousRole, requestedSkillIds = command.skillIds, skillsById = skillsById)
        }

        if (existingRolesById.isNotEmpty()) {
            candidatePreviousRoleRepository.deleteAll(existingRolesById.values)
        }
    }

    private fun syncPreviousRoleSkills(
        previousRole: CandidatePreviousRoleDbo,
        requestedSkillIds: List<UUID>,
        skillsById: Map<UUID, SkillDbo>,
    ) {
        val requestedIds = requestedSkillIds.distinct().toSet()
        val existingLinksBySkillId = previousRole.skillLinks.associateBy { it.skill.id }

        val linksToRemove =
            existingLinksBySkillId
                .filterKeys { skillId -> skillId !in requestedIds }
                .values
                .toList()
        if (linksToRemove.isNotEmpty()) {
            candidatePreviousRoleSkillRepository.deleteAll(linksToRemove)
        }

        val newLinks =
            requestedIds
                .filter { skillId -> skillId !in existingLinksBySkillId }
                .map { skillId ->
                    CandidatePreviousRoleSkillDbo(
                        previousRole = previousRole,
                        skill = skillsById.getValue(skillId),
                    )
                }
        if (newLinks.isNotEmpty()) {
            candidatePreviousRoleSkillRepository.saveAll(newLinks)
        }
    }

    private fun loadSkillsById(skillIds: Collection<UUID>): Map<UUID, SkillDbo> {
        if (skillIds.isEmpty()) {
            return emptyMap()
        }

        val skillsById =
            skillRepository
                .findAllById(skillIds.distinct())
                .associateBy(SkillDbo::id)
        val missingSkillIds = skillIds.filterNot(skillsById::containsKey).distinct()
        if (missingSkillIds.isNotEmpty()) {
            throw UnknownSkillException(missingSkillIds)
        }

        return skillsById
    }

    private fun loadActiveProfile(userId: UUID): CandidateProfileDbo {
        log.info("Looking up active candidate profile for userId={}", userId)
        val profile = candidateProfileRepository.findDetailedByUserIdAndDeletedAtIsNull(userId)
        if (profile == null) {
            log.warn("No active candidate profile found for userId={}. Did provisioning succeed?", userId)
            throw CandidateProfileNotFoundException(userId)
        }
        return profile
    }
}
