package com.hiringapp.matching.service.review

import com.hiringapp.matching.client.MatchingDownstreamClient
import com.hiringapp.matching.service.CandidateInterestDigestService
import com.hiringapp.matching.persistence.model.ActorType
import com.hiringapp.matching.persistence.model.CandidateReviewInvitationDbo
import com.hiringapp.matching.persistence.model.ReviewActivityType
import com.hiringapp.matching.persistence.repository.CandidateReviewRepository
import com.hiringapp.matching.persistence.repository.InvitationRepository
import com.hiringapp.shared.auth.AuthenticatedUserPrincipal
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

@Service
class CandidateReviewInvitationService(
    private val reviewRepository: CandidateReviewRepository,
    private val invitationRepository: InvitationRepository,
    private val downstreamClient: MatchingDownstreamClient,
    private val validation: ReviewValidation,
    private val activityWriter: ReviewActivityWriter,
    private val digestService: CandidateInterestDigestService,
) {
    @Transactional(readOnly = true)
    fun listByReview(
        principal: AuthenticatedUserPrincipal,
        jobId: UUID,
        candidateUserId: UUID,
    ): List<CandidateReviewInvitationDbo> {
        val employer = downstreamClient.readEmployerContext(principal)
        val companyId = validation.requireCompany(employer.company)
        validation.requireJobInCompany(principal, employer, jobId, companyId)
        val review = reviewRepository.findActiveByCompanyJobAndCandidate(companyId, jobId, candidateUserId)
            ?: return emptyList()
        return invitationRepository.findByReviewId(review.id)
    }

    @Transactional
    fun invite(
        principal: AuthenticatedUserPrincipal,
        jobId: UUID,
        candidateUserId: UUID,
        message: String?,
    ): CandidateReviewInvitationDbo {
        if (message != null && message.trim().length > 1200) {
            throw IllegalArgumentException("Invitation message must not exceed 1200 characters")
        }
        val employer = downstreamClient.readEmployerContext(principal)
        val companyId = validation.requireCompany(employer.company)
        validation.requireJobInCompany(principal, employer, jobId, companyId)
        validation.requireMutator(employer, jobId)

        if (invitationRepository.findPendingByCompanyJobAndCandidate(companyId, jobId, candidateUserId) != null) {
            throw IllegalStateException("A pending invitation already exists for this candidate and job")
        }
        val review = reviewRepository.findActiveByCompanyJobAndCandidate(companyId, jobId, candidateUserId)
            ?: throw NoSuchElementException("Review not found. Start a review before inviting.")

        val invitation = CandidateReviewInvitationDbo(review = review, employerUserId = principal.userId, message = message)
        val saved = invitationRepository.save(invitation)

        review.touchLastActivityAt()
        reviewRepository.save(review)
        activityWriter.write(review, ReviewActivityType.REVIEW_INVITED, principal.userId, mapOf("invitationId" to saved.id.toString()))

        return saved
    }

    @Transactional(readOnly = true)
    fun listForCandidate(principal: AuthenticatedUserPrincipal): List<CandidateReviewInvitationDbo> =
        invitationRepository.findByCandidateUserId(principal.userId)

    @Transactional
    fun accept(principal: AuthenticatedUserPrincipal, invitationId: UUID): CandidateReviewInvitationDbo {
        val invitation = invitationRepository.findById(invitationId)
            .orElseThrow { NoSuchElementException("Invitation $invitationId not found") }
        if (invitation.candidateUserId != principal.userId) throw IllegalStateException("Invitation does not belong to this candidate")
        if (!invitation.isPending()) throw IllegalStateException("Invitation is not pending")

        invitation.accept()
        val updated = invitationRepository.save(invitation)
        val review = reviewRepository.findById(invitation.reviewId)
            .orElseThrow { NoSuchElementException("Review not found for invitation $invitationId") }

        review.touchLastActivityAt()
        reviewRepository.save(review)
        activityWriter.write(review, ReviewActivityType.REVIEW_INVITATION_ACCEPTED, principal.userId, mapOf("invitationId" to invitationId.toString()), ActorType.CANDIDATE_USER)

        digestService.addInterestEvent(
            interestEventId = invitationId,
            employerUserId = invitation.employerUserId,
            companyId = invitation.companyId,
            jobId = invitation.jobId,
            candidateUserId = invitation.candidateUserId,
            reviewId = invitation.reviewId,
            source = "INVITATION_ACCEPTED",
        )

        return updated
    }

    @Transactional
    fun decline(principal: AuthenticatedUserPrincipal, invitationId: UUID): CandidateReviewInvitationDbo {
        val invitation = invitationRepository.findById(invitationId)
            .orElseThrow { NoSuchElementException("Invitation $invitationId not found") }
        if (invitation.candidateUserId != principal.userId) throw IllegalStateException("Invitation does not belong to this candidate")
        if (!invitation.isPending()) throw IllegalStateException("Invitation is not pending")

        invitation.decline()
        val updated = invitationRepository.save(invitation)
        val review = reviewRepository.findById(invitation.reviewId)
            .orElseThrow { NoSuchElementException("Review not found for invitation $invitationId") }

        review.touchLastActivityAt()
        reviewRepository.save(review)
        activityWriter.write(review, ReviewActivityType.REVIEW_INVITATION_DECLINED, principal.userId, mapOf("invitationId" to invitationId.toString()), ActorType.CANDIDATE_USER)

        return updated
    }

    @Transactional
    fun cancel(principal: AuthenticatedUserPrincipal, invitationId: UUID): CandidateReviewInvitationDbo {
        val employer = downstreamClient.readEmployerContext(principal)
        validation.requireCompany(employer.company)

        val invitation = invitationRepository.findById(invitationId)
            .orElseThrow { NoSuchElementException("Invitation $invitationId not found") }
        if (!invitation.isPending()) throw IllegalStateException("Invitation is not pending")

        invitation.cancel()
        return invitationRepository.save(invitation)
    }
}
