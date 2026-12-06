package com.hiringapp.candidate.controller.skill

import com.hiringapp.candidate.controller.response.profile.CandidateSkillResponse
import com.hiringapp.candidate.controller.response.skill.CandidateSkillSearchResponse
import com.hiringapp.candidate.mapper.skill.SkillHttpMapper
import com.hiringapp.candidate.persistence.repository.skill.SkillRepository
import com.hiringapp.shared.web.openapi.HiringAppOpenApiFactory
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.context.annotation.Lazy
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/candidate/skills")
@Tag(name = "Candidate skills", description = "Shared skills catalog lookup for candidate profiles.")
class SkillController(
    @param:Lazy
    private val skillRepository: SkillRepository,
    private val skillHttpMapper: SkillHttpMapper,
) {
    @GetMapping
    @Operation(
        summary = "Search shared skills",
        description = "Searches the shared skills catalog by name. Returns up to 20 matching skills ordered by name.",
        security = [SecurityRequirement(name = HiringAppOpenApiFactory.SESSION_COOKIE_SECURITY_SCHEME)],
    )
    fun searchSkills(
        @RequestParam(name = "q", defaultValue = "")
        query: String,
    ): ResponseEntity<CandidateSkillSearchResponse> {
        val trimmed = query.trim()
        val results =
            if (trimmed.length < 2) {
                emptyList()
            } else {
                skillRepository.findByNameContainingIgnoreCaseOrderByName(trimmed)
            }

        return ResponseEntity.ok(
            CandidateSkillSearchResponse(
                skills = results.map(skillHttpMapper::toResponse),
            ),
        )
    }
}
