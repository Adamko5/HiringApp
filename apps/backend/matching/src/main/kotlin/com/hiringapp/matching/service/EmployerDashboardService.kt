package com.hiringapp.matching.service

import com.hiringapp.matching.client.CandidateDiscoveryProfileResponse
import com.hiringapp.matching.client.EmployerJobMatchingContextResponse
import com.hiringapp.matching.client.MatchingDownstreamClient
import com.hiringapp.matching.persistence.model.SavedCandidateDbo
import com.hiringapp.matching.persistence.repository.SavedCandidateRepository
import com.hiringapp.matching.service.review.CandidateReviewService
import com.hiringapp.shared.auth.AuthenticatedUserPrincipal
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.Locale
import java.util.UUID
import kotlin.math.min

@Service
class EmployerDashboardService(
    private val downstreamClient: MatchingDownstreamClient,
    private val savedCandidateRepository: SavedCandidateRepository,
    private val reviewService: CandidateReviewService,
) {
    @Transactional(readOnly = true)
    fun readDashboard(principal: AuthenticatedUserPrincipal): EmployerDashboard {
        val context = downstreamClient.readEmployerContext(principal)
        val defaultJobId = context.jobs.firstOrNull()?.jobId
        val savedCount =
            defaultJobId?.let { readShortlistedCandidateIds(principal, it, tolerateReviewUnavailable = true).size.toLong() } ?: 0
        val discoverableCount =
            if (context.discoveryAccessState == "READY" && context.jobContextState == "HAS_JOBS") {
                downstreamClient.countCandidates(principal)
            } else {
                null
            }

        return EmployerDashboard(
            employerUserId = context.employerUserId,
            discoveryAccessState = context.discoveryAccessState,
            jobContextState = context.jobContextState,
            company = context.company,
            jobs = context.jobs,
            defaultJobId = defaultJobId,
            savedCandidateCount = savedCount,
            totalDiscoverableCandidateCount = discoverableCount,
        )
    }

    @Transactional(readOnly = true)
    fun listCandidates(
        principal: AuthenticatedUserPrincipal,
        jobId: UUID,
        filters: CandidateSearchFilters,
    ): CandidateSearchResultPage {
        val job = downstreamClient.readJobContext(principal, jobId)
        val savedIds = readShortlistedCandidateIds(principal, jobId)
        val scored =
            downstreamClient
                .listCandidates(principal)
                .filter { matchesFilters(it, filters, savedIds) }
                .map { toCard(it, job, savedIds) }
                .sortedWith(
                    compareByDescending<CandidateCard> { it.relevanceScore }
                        .thenByDescending { it.saved }
                        .thenByDescending { it.completenessScore }
                        .thenBy { it.candidateUserId },
                )

        val paged = scored.drop(filters.offset).take(filters.limit)
        return CandidateSearchResultPage(
            jobId = jobId,
            total = scored.size,
            limit = filters.limit,
            offset = filters.offset,
            candidates = paged,
        )
    }

    @Transactional(readOnly = true)
    fun readCandidate(
        principal: AuthenticatedUserPrincipal,
        jobId: UUID,
        candidateUserId: UUID,
    ): CandidateDetail {
        val job = downstreamClient.readJobContext(principal, jobId)
        val candidate = downstreamClient.readCandidate(principal, candidateUserId) ?: throw NoSuchElementException("Candidate not found")
        val savedIds = readShortlistedCandidateIds(principal, jobId)
        return CandidateDetail(
            candidate = toCard(candidate, job, savedIds),
            summary = candidate.summary,
            previousRoles = candidate.previousRoles,
            skills = candidate.skills,
            hasCv = candidate.hasCv,
        )
    }

    @Transactional
    fun saveCandidate(
        principal: AuthenticatedUserPrincipal,
        jobId: UUID,
        candidateUserId: UUID,
    ) {
        downstreamClient.readJobContext(principal, jobId)
        downstreamClient.readCandidate(principal, candidateUserId) ?: throw NoSuchElementException("Candidate not found")

        // Compatibility mirror: keep old saved_candidates table in sync
        if (!savedCandidateRepository.existsByEmployerUserIdAndJobIdAndCandidateUserId(principal.userId, jobId, candidateUserId)) {
            savedCandidateRepository.save(SavedCandidateDbo(principal.userId, jobId, candidateUserId))
        }

        // Update team review shortlist (source of truth)
        reviewService.setShortlisted(principal, jobId, candidateUserId, shortlisted = true)
    }

    @Transactional
    fun unsaveCandidate(
        principal: AuthenticatedUserPrincipal,
        jobId: UUID,
        candidateUserId: UUID,
    ) {
        downstreamClient.readJobContext(principal, jobId)

        // Compatibility mirror: clear old personal rows so the legacy table cannot keep a team shortlist alive.
        savedCandidateRepository.deleteByJobIdAndCandidateUserId(jobId, candidateUserId)

        // Unshortlist on team review (source of truth)
        reviewService.setShortlisted(principal, jobId, candidateUserId, shortlisted = false)
    }

    private fun readShortlistedCandidateIds(
        principal: AuthenticatedUserPrincipal,
        jobId: UUID,
        tolerateReviewUnavailable: Boolean = false,
    ): Set<UUID> {
        val legacySavedIds =
            savedCandidateRepository
                .findByEmployerUserIdAndJobId(principal.userId, jobId)
                .mapTo(mutableSetOf()) { it.candidateUserId }
        val teamShortlistedIds =
            try {
                reviewService.listShortlistedCandidateIds(principal, jobId)
            } catch (exception: IllegalStateException) {
                if (tolerateReviewUnavailable) emptySet() else throw exception
            }
        return legacySavedIds + teamShortlistedIds
    }

    private fun matchesFilters(
        candidate: CandidateDiscoveryProfileResponse,
        filters: CandidateSearchFilters,
        savedIds: Set<UUID>,
    ): Boolean {
        if (filters.savedOnly && candidate.candidateUserId !in savedIds) return false
        if (filters.availabilityStatus != null && candidate.availabilityStatus != filters.availabilityStatus) return false
        if (filters.countryCode != null &&
            candidate.countryCode?.uppercase(Locale.ROOT) != filters.countryCode.uppercase(Locale.ROOT)
        ) {
            return false
        }
        if (filters.minimumYearsOfExperience != null && (candidate.yearsOfExperience ?: 0) < filters.minimumYearsOfExperience) return false
        if (filters.skillIds.isNotEmpty() && candidate.skills.none { it.skillId in filters.skillIds }) return false
        val query = filters.query?.trim()?.lowercase(Locale.ROOT)
        if (!query.isNullOrBlank() && !candidate.searchText().contains(query)) return false
        return true
    }

    private fun CandidateDiscoveryProfileResponse.searchText(): String =
        listOfNotNull(
            displayLabel.takeIf { identityMode != "ANONYMOUS" },
            headline,
            summary,
            city,
            countryCode,
            primaryRoleTitle,
            availabilityStatus,
            skills.joinToString(" ") { it.name },
            previousRoles.joinToString(" ") { role -> listOfNotNull(role.jobTitle, role.description).joinToString(" ") },
        ).joinToString(" ").lowercase(Locale.ROOT)

    private fun toCard(
        candidate: CandidateDiscoveryProfileResponse,
        job: EmployerJobMatchingContextResponse,
        savedIds: Set<UUID>,
    ): CandidateCard {
        val scoring = score(candidate, job)
        return CandidateCard(
            candidateUserId = candidate.candidateUserId,
            identityMode = candidate.identityMode,
            displayLabel = candidate.displayLabel,
            headline = candidate.headline,
            primaryRoleTitle = candidate.primaryRoleTitle,
            city = candidate.city,
            countryCode = candidate.countryCode,
            yearsOfExperience = candidate.yearsOfExperience,
            availabilityStatus = candidate.availabilityStatus,
            topSkills = candidate.skills.take(6),
            relevanceScore = scoring.first,
            scoreFactors = scoring.second,
            saved = candidate.candidateUserId in savedIds,
            completenessScore = candidate.completenessScore,
            hasPhoto = candidate.hasPhoto,
        )
    }

    private fun score(
        candidate: CandidateDiscoveryProfileResponse,
        job: EmployerJobMatchingContextResponse,
    ): Pair<Int, List<String>> {
        var score = 0
        val factors = mutableListOf<String>()
        val candidateSkillIds = candidate.skills.map { it.skillId }.toSet()
        val required = job.skills.filter { it.requirementLevel == "REQUIRED" }
        val preferred = job.skills.filter { it.requirementLevel != "REQUIRED" }
        val requiredMatches = required.count { it.skillId in candidateSkillIds }
        val preferredMatches = preferred.count { it.skillId in candidateSkillIds }

        if (required.isNotEmpty()) {
            val points = ((requiredMatches.toDouble() / required.size) * 42).toInt()
            score += points
            if (requiredMatches > 0) factors.add("$requiredMatches required skill match${if (requiredMatches == 1) "" else "es"}")
        }
        if (preferred.isNotEmpty()) {
            val points = ((preferredMatches.toDouble() / preferred.size) * 18).toInt()
            score += points
            if (preferredMatches > 0) factors.add("$preferredMatches preferred skill match${if (preferredMatches == 1) "" else "es"}")
        }

        val jobText =
            "${job.title} ${job.description} ${job.requirements.orEmpty()} ${job.responsibilities.orEmpty()}".lowercase(
                Locale.ROOT,
            )
        val roleText = "${candidate.headline.orEmpty()} ${candidate.primaryRoleTitle.orEmpty()}".lowercase(Locale.ROOT)
        if (roleText.isNotBlank() && roleText.split(" ").any { it.length > 3 && it in jobText }) {
            score += 10
            factors.add("Role text lines up")
        }
        if (job.remoteAllowed || (!job.countryCode.isNullOrBlank() && job.countryCode.equals(candidate.countryCode, ignoreCase = true))) {
            score += 8
            factors.add(if (job.remoteAllowed) "Remote-compatible" else "Location match")
        }
        if (candidate.availabilityStatus == "ACTIVELY_LOOKING") {
            score += 8
            factors.add("Actively looking")
        }
        val experience = candidate.yearsOfExperience ?: 0
        if (experience >= 3) {
            score += min(8, experience)
            factors.add("$experience years experience")
        }
        score += (candidate.completenessScore / 20).coerceAtMost(6)
        if (candidate.completenessScore >= 70) factors.add("Complete profile")

        return score.coerceIn(0, 100) to factors.take(3)
    }
}
