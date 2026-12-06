package com.hiringapp.matching.service.review

import com.hiringapp.matching.client.MatchingDownstreamClient
import com.hiringapp.matching.persistence.model.CandidateReviewDbo
import com.hiringapp.matching.persistence.model.CandidateReviewNoteDbo
import com.hiringapp.matching.persistence.model.CandidateReviewStatus
import com.hiringapp.matching.persistence.model.NoteVisibility
import com.hiringapp.matching.persistence.model.ReviewActivityType
import com.hiringapp.matching.persistence.model.CandidateReviewActivityDbo
import com.hiringapp.matching.persistence.repository.CandidateReviewRepository
import com.hiringapp.matching.persistence.repository.ReviewActivityRepository
import com.hiringapp.matching.persistence.repository.ReviewNoteRepository
import com.hiringapp.shared.auth.AuthenticatedUserPrincipal
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.stereotype.Service
import org.springframework.transaction.PlatformTransactionManager
import org.springframework.transaction.TransactionDefinition
import org.springframework.transaction.annotation.Transactional
import org.springframework.transaction.support.TransactionTemplate
import java.util.UUID

@Service
class CandidateReviewService(
    private val reviewRepository: CandidateReviewRepository,
    private val noteRepository: ReviewNoteRepository,
    private val activityRepository: ReviewActivityRepository,
    private val downstreamClient: MatchingDownstreamClient,
    private val validation: ReviewValidation,
    private val activityWriter: ReviewActivityWriter,
    private val transactionManager: PlatformTransactionManager,
) {
    @Transactional(readOnly = true)
    fun listReviews(principal: AuthenticatedUserPrincipal, jobId: UUID): List<CandidateReviewDbo> {
        val employer = downstreamClient.readEmployerContext(principal)
        val companyId = validation.requireCompany(employer.company)
        validation.requireJobInCompany(principal, employer, jobId, companyId)
        return reviewRepository.findActiveByCompanyAndJob(companyId, jobId)
    }

    @Transactional(readOnly = true)
    fun getReview(principal: AuthenticatedUserPrincipal, jobId: UUID, candidateUserId: UUID): CandidateReviewDbo {
        val employer = downstreamClient.readEmployerContext(principal)
        val companyId = validation.requireCompany(employer.company)
        validation.requireJobInCompany(principal, employer, jobId, companyId)
        return reviewRepository.findActiveByCompanyJobAndCandidate(companyId, jobId, candidateUserId)
            ?: throw NoSuchElementException("Review not found for job=$jobId candidate=$candidateUserId")
    }

    @Transactional
    fun getOrCreateReview(principal: AuthenticatedUserPrincipal, jobId: UUID, candidateUserId: UUID): CandidateReviewDbo {
        val employer = downstreamClient.readEmployerContext(principal)
        val companyId = validation.requireCompany(employer.company)
        validation.requireJobInCompany(principal, employer, jobId, companyId)
        val existing = reviewRepository.findActiveByCompanyJobAndCandidate(companyId, jobId, candidateUserId)
        if (existing != null) return existing
        validateCandidateDiscoverable(principal, candidateUserId)
        return createReview(companyId, jobId, candidateUserId, shortlisted = false, performedByUserId = principal.userId, source = "EXPLICIT_REVIEW")
    }

    @Transactional
    fun setShortlisted(principal: AuthenticatedUserPrincipal, jobId: UUID, candidateUserId: UUID, shortlisted: Boolean): CandidateReviewDbo? {
        val employer = downstreamClient.readEmployerContext(principal)
        val companyId = validation.requireCompany(employer.company)
        validation.requireJobInCompany(principal, employer, jobId, companyId)
        validation.requireMutator(employer, jobId)

        val review = reviewRepository.findActiveByCompanyJobAndCandidate(companyId, jobId, candidateUserId)
            ?: run {
                if (!shortlisted) return null
                validateCandidateDiscoverable(principal, candidateUserId)
                return createReview(companyId, jobId, candidateUserId, shortlisted = true, performedByUserId = principal.userId, source = "SHORTLIST")
            }

        if (review.shortlisted == shortlisted) return review
        review.shortlisted = shortlisted
        review.touchLastActivityAt()
        reviewRepository.save(review)
        activityWriter.write(review, ReviewActivityType.SHORTLIST_CHANGED, principal.userId, mapOf("shortlisted" to shortlisted))
        return review
    }

    @Transactional
    fun updateStatus(principal: AuthenticatedUserPrincipal, jobId: UUID, candidateUserId: UUID, reviewVersion: Long, newStatus: CandidateReviewStatus): CandidateReviewDbo {
        val employer = downstreamClient.readEmployerContext(principal)
        val companyId = validation.requireCompany(employer.company)
        validation.requireJobInCompany(principal, employer, jobId, companyId)
        validation.requireMutator(employer, jobId)

        val review = reviewRepository.findActiveByCompanyJobAndCandidate(companyId, jobId, candidateUserId)
            ?: throw NoSuchElementException("Review not found for job=$jobId candidate=$candidateUserId")
        if (review.version != reviewVersion) throw IllegalStateException("Review was modified concurrently. Expected version $reviewVersion but found ${review.version}")

        val previousStatus = review.status
        if (previousStatus == newStatus) return review
        review.status = newStatus
        review.touchLastActivityAt()
        reviewRepository.save(review)
        activityWriter.write(review, ReviewActivityType.STATUS_CHANGED, principal.userId, mapOf("fromStatus" to previousStatus.name, "toStatus" to newStatus.name))
        return review
    }

    // === Notes ===

    @Transactional(readOnly = true)
    fun listNotes(principal: AuthenticatedUserPrincipal, jobId: UUID, candidateUserId: UUID, limit: Int = 20): List<CandidateReviewNoteDbo> {
        val employer = downstreamClient.readEmployerContext(principal)
        val companyId = validation.requireCompany(employer.company)
        validation.requireJobInCompany(principal, employer, jobId, companyId)
        val review = reviewRepository.findActiveByCompanyJobAndCandidate(companyId, jobId, candidateUserId) ?: return emptyList()
        return noteRepository.findActiveByReviewId(review.id).take(limit)
    }

    @Transactional
    fun addNote(principal: AuthenticatedUserPrincipal, jobId: UUID, candidateUserId: UUID, body: String, clientRequestId: UUID? = null): CandidateReviewNoteDbo {
        validateNoteBody(body)
        val employer = downstreamClient.readEmployerContext(principal)
        val companyId = validation.requireCompany(employer.company)
        validation.requireJobInCompany(principal, employer, jobId, companyId)
        validation.requireMutator(employer, jobId)

        val review = getOrCreateReviewInternal(principal, companyId, jobId, candidateUserId)
        if (clientRequestId != null) {
            noteRepository.findActiveByReviewAndAuthorAndClientRequestId(review.id, principal.userId, clientRequestId)?.let { return it }
        }

        val note = CandidateReviewNoteDbo(reviewId = review.id, authorEmployerUserId = principal.userId, body = body, visibility = NoteVisibility.TEAM_INTERNAL, clientRequestId = clientRequestId)
        val saved = noteRepository.save(note)
        review.touchLastActivityAt()
        reviewRepository.save(review)
        activityWriter.write(review, ReviewActivityType.NOTE_ADDED, principal.userId, mapOf("noteId" to saved.id.toString()))
        return saved
    }

    @Transactional
    fun updateNote(principal: AuthenticatedUserPrincipal, noteId: UUID, body: String, expectedVersion: Long): CandidateReviewNoteDbo {
        validateNoteBody(body)
        val employer = downstreamClient.readEmployerContext(principal)
        validation.requireCompany(employer.company)

        val note = noteRepository.findById(noteId).orElseThrow { NoSuchElementException("Note $noteId not found") }
        if (note.isDeleted()) throw NoSuchElementException("Note $noteId has been deleted")
        if (note.version != expectedVersion) throw IllegalStateException("Note was modified concurrently. Expected version $expectedVersion but found ${note.version}")

        val review = reviewRepository.findById(note.reviewId).orElseThrow { NoSuchElementException("Review not found for note $noteId") }
        validation.requireMutator(employer, review.jobId)

        if (note.body == body.trim()) return note
        note.edit(body, principal.userId)
        val updated = noteRepository.save(note)
        review.touchLastActivityAt()
        reviewRepository.save(review)
        activityWriter.write(review, ReviewActivityType.NOTE_EDITED, principal.userId, mapOf("noteId" to noteId.toString()))
        return updated
    }

    // === Assignment ===

    @Transactional
    fun setAssignee(principal: AuthenticatedUserPrincipal, jobId: UUID, candidateUserId: UUID, assigneeUserId: UUID?, reviewVersion: Long): CandidateReviewDbo {
        val employer = downstreamClient.readEmployerContext(principal)
        val companyId = validation.requireCompany(employer.company)
        validation.requireJobInCompany(principal, employer, jobId, companyId)
        validation.requireMutator(employer, jobId)

        val review = reviewRepository.findActiveByCompanyJobAndCandidate(companyId, jobId, candidateUserId)
            ?: throw NoSuchElementException("Review not found for job=$jobId candidate=$candidateUserId")
        if (review.version != reviewVersion) throw IllegalStateException("Review was modified concurrently. Expected version $reviewVersion but found ${review.version}")
        if (review.assignedEmployerUserId == assigneeUserId) return review

        val previousAssignee = review.assignedEmployerUserId
        review.assignedEmployerUserId = assigneeUserId
        review.touchLastActivityAt()
        reviewRepository.save(review)
        activityWriter.write(review, ReviewActivityType.ASSIGNMENT_CHANGED, principal.userId, mapOf("previousAssignee" to (previousAssignee?.toString() ?: ""), "newAssignee" to (assigneeUserId?.toString() ?: "")))
        return review
    }

    // === Activity ===

    @Transactional(readOnly = true)
    fun readActivity(principal: AuthenticatedUserPrincipal, jobId: UUID, candidateUserId: UUID): List<CandidateReviewActivityDbo> {
        val employer = downstreamClient.readEmployerContext(principal)
        val companyId = validation.requireCompany(employer.company)
        validation.requireJobInCompany(principal, employer, jobId, companyId)
        val review = reviewRepository.findActiveByCompanyJobAndCandidate(companyId, jobId, candidateUserId) ?: return emptyList()
        return activityRepository.findActiveByReviewId(review.id)
    }

    @Transactional(readOnly = true)
    fun listShortlistedCandidateIds(principal: AuthenticatedUserPrincipal, jobId: UUID): Set<UUID> {
        val employer = downstreamClient.readEmployerContext(principal)
        val companyId = validation.requireCompany(employer.company)
        validation.requireJobInCompany(principal, employer, jobId, companyId)
        return reviewRepository.findShortlistedByCompanyAndJob(companyId, jobId).mapTo(mutableSetOf()) { it.candidateUserId }
    }

    // === Dashboard summaries ===

    data class ReviewSummaryByJob(
        val jobId: UUID,
        val totalReviews: Int,
        val shortlistedCount: Int,
        val statusCounts: Map<CandidateReviewStatus, Int>,
        val recentActivity: List<CandidateReviewActivityDbo>,
    )

    @Transactional(readOnly = true)
    fun getReviewSummariesByJob(principal: AuthenticatedUserPrincipal, jobIds: Set<UUID>, recentActivityLimit: Int = 5): List<ReviewSummaryByJob> {
        if (jobIds.isEmpty()) return emptyList()
        val employer = downstreamClient.readEmployerContext(principal)
        val companyId = validation.requireCompany(employer.company)
        val reviews = reviewRepository.findActiveByCompanyAndJobs(companyId, jobIds)
        val reviewsByJob = reviews.groupBy { it.jobId }
        val allActivities = activityRepository.findByReviewIds(reviews.map { it.id }.toSet())
        val activitiesByReviewId = allActivities.groupBy { it.reviewId }

        return jobIds.map { jobId ->
            val jobReviews = reviewsByJob[jobId].orEmpty()
            val statusCounts = CandidateReviewStatus.entries.associateWith { status -> jobReviews.count { it.status == status } }
            val shortlistedCount = jobReviews.count { it.shortlisted }
            val recentActivity = jobReviews.map { it.id }.toSet()
                .flatMap { activitiesByReviewId[it].orEmpty() }
                .sortedWith(compareByDescending<CandidateReviewActivityDbo> { it.occurredAt }.thenByDescending { it.id })
                .take(recentActivityLimit)
            ReviewSummaryByJob(jobId = jobId, totalReviews = jobReviews.size, shortlistedCount = shortlistedCount, statusCounts = statusCounts, recentActivity = recentActivity)
        }
    }

    // === Private ===

    @Transactional
    fun deleteNote(principal: AuthenticatedUserPrincipal, noteId: UUID, expectedVersion: Long) {
        val employer = downstreamClient.readEmployerContext(principal)
        validation.requireCompany(employer.company)
        val note = noteRepository.findById(noteId).orElseThrow { NoSuchElementException("Note $noteId not found") }
        if (note.isDeleted()) return
        if (note.version != expectedVersion) throw IllegalStateException("Note was modified concurrently. Expected version $expectedVersion but found ${note.version}")

        val review = reviewRepository.findById(note.reviewId).orElseThrow { NoSuchElementException("Review not found for note $noteId") }
        validation.requireMutator(employer, review.jobId)

        note.softDelete()
        noteRepository.save(note)
        review.touchLastActivityAt()
        reviewRepository.save(review)
        activityWriter.write(review, ReviewActivityType.NOTE_DELETED, principal.userId, mapOf("noteId" to noteId.toString()))
    }

    private fun getOrCreateReviewInternal(principal: AuthenticatedUserPrincipal, companyId: UUID, jobId: UUID, candidateUserId: UUID): CandidateReviewDbo {
        val existing = reviewRepository.findActiveByCompanyJobAndCandidate(companyId, jobId, candidateUserId)
        if (existing != null) return existing
        validateCandidateDiscoverable(principal, candidateUserId)
        return createReview(companyId, jobId, candidateUserId, shortlisted = false, performedByUserId = principal.userId, source = "NOTE")
    }

    private fun createReview(companyId: UUID, jobId: UUID, candidateUserId: UUID, shortlisted: Boolean, performedByUserId: UUID, source: String): CandidateReviewDbo {
        return TransactionTemplate(transactionManager).apply { propagationBehavior = TransactionDefinition.PROPAGATION_REQUIRES_NEW }.execute {
            val review = CandidateReviewDbo(companyId = companyId, jobId = jobId, candidateUserId = candidateUserId, shortlisted = shortlisted, status = CandidateReviewStatus.REVIEWING)
            try {
                val saved = reviewRepository.saveAndFlush(review)
                activityWriter.write(saved, ReviewActivityType.REVIEW_CREATED, performedByUserId, mapOf("source" to source))
                saved
            } catch (ex: DataIntegrityViolationException) {
                reviewRepository.findActiveByCompanyJobAndCandidate(companyId, jobId, candidateUserId) ?: throw ex
            }
        }
    }

    private fun validateNoteBody(body: String) {
        val trimmed = body.trim()
        if (trimmed.isEmpty()) throw IllegalArgumentException("Note body must not be empty")
        if (trimmed.length > 3000) throw IllegalArgumentException("Note body must not exceed 3000 characters")
    }

    private fun validateCandidateDiscoverable(principal: AuthenticatedUserPrincipal, candidateUserId: UUID) {
        downstreamClient.readCandidate(principal, candidateUserId) ?: throw NoSuchElementException("Candidate $candidateUserId is no longer discoverable")
    }
}