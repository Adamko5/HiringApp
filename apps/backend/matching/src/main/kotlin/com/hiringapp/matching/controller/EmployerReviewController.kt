package com.hiringapp.matching.controller

import com.hiringapp.matching.controller.request.AssignReviewRequest
import com.hiringapp.matching.controller.request.ChangeStatusRequest
import com.hiringapp.matching.controller.request.CreateInvitationRequest
import com.hiringapp.matching.controller.request.CreateNoteRequest
import com.hiringapp.matching.controller.request.UpdateNoteRequest
import com.hiringapp.matching.controller.response.ActivityResponse
import com.hiringapp.matching.controller.response.InvitationResponse
import com.hiringapp.matching.controller.response.NoteResponse
import com.hiringapp.matching.controller.response.ReviewResponse
import com.hiringapp.matching.mapper.ActivityMapper
import com.hiringapp.matching.mapper.InvitationMapper
import com.hiringapp.matching.mapper.NoteMapper
import com.hiringapp.matching.mapper.ReviewMapper
import com.hiringapp.matching.persistence.model.CandidateReviewStatus
import com.hiringapp.matching.service.review.CandidateReviewInvitationService
import com.hiringapp.matching.service.review.CandidateReviewService
import com.hiringapp.shared.auth.AuthenticatedUserPrincipal
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PatchMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import java.util.UUID

@RestController
@RequestMapping("/api/matching/employer")
class EmployerReviewController(
    private val reviewService: CandidateReviewService,
    private val invitationService: CandidateReviewInvitationService,
    private val noteMapper: NoteMapper,
    private val reviewMapper: ReviewMapper,
    private val invitationMapper: InvitationMapper,
    private val activityMapper: ActivityMapper,
) {
    @GetMapping("/jobs/{jobId}/reviews/{candidateUserId}/notes")
    fun listNotes(
        @AuthenticationPrincipal principal: AuthenticatedUserPrincipal,
        @PathVariable jobId: UUID,
        @PathVariable candidateUserId: UUID,
        @RequestParam(defaultValue = "20") limit: Int,
    ): List<NoteResponse> {
        val effectiveLimit = limit.coerceIn(1, 50)
        val notes = reviewService.listNotes(principal, jobId, candidateUserId, effectiveLimit)
        return notes.map { noteMapper.map(it) }
    }

    @PostMapping("/jobs/{jobId}/reviews/{candidateUserId}/notes")
    fun addNote(
        @AuthenticationPrincipal principal: AuthenticatedUserPrincipal,
        @PathVariable jobId: UUID,
        @PathVariable candidateUserId: UUID,
        @Valid @RequestBody request: CreateNoteRequest,
    ): ResponseEntity<NoteResponse> {
        val note =
            reviewService.addNote(
                principal = principal,
                jobId = jobId,
                candidateUserId = candidateUserId,
                body = request.body,
                clientRequestId = request.clientRequestId,
            )
        return ResponseEntity.status(HttpStatus.CREATED).body(noteMapper.map(note))
    }

    @PatchMapping("/review-notes/{noteId}")
    fun updateNote(
        @AuthenticationPrincipal principal: AuthenticatedUserPrincipal,
        @PathVariable noteId: UUID,
        @Valid @RequestBody request: UpdateNoteRequest,
    ): NoteResponse {
        val note =
            reviewService.updateNote(
                principal = principal,
                noteId = noteId,
                body = request.body,
                expectedVersion = request.expectedVersion,
            )
        return noteMapper.map(note)
    }

    @DeleteMapping("/review-notes/{noteId}")
    fun deleteNote(
        @AuthenticationPrincipal principal: AuthenticatedUserPrincipal,
        @PathVariable noteId: UUID,
        @RequestParam expectedVersion: Long,
    ): ResponseEntity<Void> {
        reviewService.deleteNote(principal, noteId, expectedVersion)
        return ResponseEntity.noContent().build()
    }

    // === Reviews & Status ===

    @GetMapping("/jobs/{jobId}/reviews")
    fun listReviews(
        @AuthenticationPrincipal principal: AuthenticatedUserPrincipal,
        @PathVariable jobId: UUID,
    ): List<ReviewResponse> {
        val reviews = reviewService.listReviews(principal, jobId)
        return reviews.map { reviewMapper.map(it) }
    }

    @GetMapping("/jobs/{jobId}/reviews/{candidateUserId}")
    fun getReview(
        @AuthenticationPrincipal principal: AuthenticatedUserPrincipal,
        @PathVariable jobId: UUID,
        @PathVariable candidateUserId: UUID,
    ): ReviewResponse {
        val review = reviewService.getReview(principal, jobId, candidateUserId)
        return reviewMapper.map(review)
    }

    @PostMapping("/jobs/{jobId}/reviews/{candidateUserId}/start")
    fun startReview(
        @AuthenticationPrincipal principal: AuthenticatedUserPrincipal,
        @PathVariable jobId: UUID,
        @PathVariable candidateUserId: UUID,
    ): ResponseEntity<ReviewResponse> {
        val review = reviewService.getOrCreateReview(principal, jobId, candidateUserId)
        return ResponseEntity.status(HttpStatus.CREATED).body(reviewMapper.map(review))
    }

    @PatchMapping("/jobs/{jobId}/reviews/{candidateUserId}/status")
    fun changeStatus(
        @AuthenticationPrincipal principal: AuthenticatedUserPrincipal,
        @PathVariable jobId: UUID,
        @PathVariable candidateUserId: UUID,
        @RequestBody request: ChangeStatusRequest,
    ): ReviewResponse {
        val newStatus =
            try {
                CandidateReviewStatus.valueOf(request.status)
            } catch (ex: IllegalArgumentException) {
                throw IllegalArgumentException(
                    "Unknown status '${request.status}'. Allowed: ${
                        CandidateReviewStatus.entries.joinToString(", ") { it.name }
                    }",
                )
            }
        val review =
            reviewService.updateStatus(principal, jobId, candidateUserId, request.expectedVersion, newStatus)
        return reviewMapper.map(review)
    }

    // === Invitations ===

    @GetMapping("/jobs/{jobId}/reviews/{candidateUserId}/invitations")
    fun listInvitations(
        @AuthenticationPrincipal principal: AuthenticatedUserPrincipal,
        @PathVariable jobId: UUID,
        @PathVariable candidateUserId: UUID,
    ): List<InvitationResponse> {
        val invitations = invitationService.listByReview(principal, jobId, candidateUserId)
        return invitations.map { invitationMapper.map(it) }
    }

    @PostMapping("/jobs/{jobId}/reviews/{candidateUserId}/invitations")
    fun createInvitation(
        @AuthenticationPrincipal principal: AuthenticatedUserPrincipal,
        @PathVariable jobId: UUID,
        @PathVariable candidateUserId: UUID,
        @Valid @RequestBody request: CreateInvitationRequest,
    ): ResponseEntity<InvitationResponse> {
        reviewService.getOrCreateReview(principal, jobId, candidateUserId)
        val invitation =
            invitationService.invite(principal, jobId, candidateUserId, request.message)
        return ResponseEntity.status(HttpStatus.CREATED).body(invitationMapper.map(invitation))
    }

    @PostMapping("/review-invitations/{invitationId}/cancel")
    fun cancelInvitation(
        @AuthenticationPrincipal principal: AuthenticatedUserPrincipal,
        @PathVariable invitationId: UUID,
    ): InvitationResponse {
        val invitation = invitationService.cancel(principal, invitationId)
        return invitationMapper.map(invitation)
    }

    // === Activity ===

    @GetMapping("/jobs/{jobId}/reviews/{candidateUserId}/activity")
    fun readActivity(
        @AuthenticationPrincipal principal: AuthenticatedUserPrincipal,
        @PathVariable jobId: UUID,
        @PathVariable candidateUserId: UUID,
        @RequestParam(defaultValue = "20") limit: Int,
    ): List<ActivityResponse> {
        val effectiveLimit = limit.coerceIn(1, 50)
        val activities = reviewService.readActivity(principal, jobId, candidateUserId).take(effectiveLimit)
        return activities.map { activityMapper.map(it) }
    }

    // === Assignment ===

    @PatchMapping("/jobs/{jobId}/reviews/{candidateUserId}/assign")
    fun assignReview(
        @AuthenticationPrincipal principal: AuthenticatedUserPrincipal,
        @PathVariable jobId: UUID,
        @PathVariable candidateUserId: UUID,
        @RequestBody request: AssignReviewRequest,
    ): ReviewResponse {
        val review =
            reviewService.setAssignee(
                principal,
                jobId,
                candidateUserId,
                request.assigneeEmployerUserId,
                request.expectedVersion,
            )
        return reviewMapper.map(review)
    }
}
