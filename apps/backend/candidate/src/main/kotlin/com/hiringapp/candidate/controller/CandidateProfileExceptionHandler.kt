package com.hiringapp.candidate.controller

import com.hiringapp.candidate.controller.profile.CandidateProfileController
import com.hiringapp.candidate.exception.profile.CandidatePreviousRoleNotFoundException
import com.hiringapp.candidate.exception.profile.CandidateProfileNotFoundException
import com.hiringapp.candidate.exception.profile.UnknownSkillException
import com.hiringapp.shared.web.problem.SharedRestExceptionHandler
import org.springframework.http.HttpStatus
import org.springframework.http.ProblemDetail
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice

@RestControllerAdvice(assignableTypes = [CandidateProfileController::class])
class CandidateProfileExceptionHandler : SharedRestExceptionHandler() {
    @ExceptionHandler(CandidateProfileNotFoundException::class)
    fun handleProfileNotFound(exception: CandidateProfileNotFoundException): ProblemDetail =
        problemDetail(
            status = HttpStatus.NOT_FOUND,
            title = "Candidate profile not found",
            detail = exception.message ?: "Candidate profile was not found.",
        )

    @ExceptionHandler(UnknownSkillException::class, CandidatePreviousRoleNotFoundException::class)
    fun handleInvalidProfileReference(exception: RuntimeException): ProblemDetail =
        problemDetail(
            status = HttpStatus.BAD_REQUEST,
            title = "Invalid candidate profile request",
            detail = exception.message ?: "The candidate profile request references invalid data.",
        )
}
