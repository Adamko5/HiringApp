package com.hiringapp.candidate.persistence.repository.profile

import com.hiringapp.candidate.persistence.model.profile.CandidateProfileDbo
import org.springframework.data.jpa.repository.EntityGraph
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import java.util.UUID

interface CandidateProfileRepository : JpaRepository<CandidateProfileDbo, UUID> {
    @EntityGraph(
        attributePaths = [
            "settings",
            "skillLinks",
            "skillLinks.skill",
            "previousRoles",
            "previousRoles.skillLinks",
            "previousRoles.skillLinks.skill",
        ],
    )
    fun findDetailedByUserIdAndDeletedAtIsNull(userId: UUID): CandidateProfileDbo?

    @EntityGraph(
        attributePaths = [
            "settings",
            "skillLinks",
            "skillLinks.skill",
            "previousRoles",
            "previousRoles.skillLinks",
            "previousRoles.skillLinks.skill",
        ],
    )
    @Query(
        """
        SELECT DISTINCT p FROM CandidateProfileDbo p
        LEFT JOIN p.settings s
        WHERE p.deletedAt IS NULL
        AND s.discoverable = true
        AND s.profileVisibility <> 'PRIVATE'
        ORDER BY p.updatedAt DESC
        """,
    )
    fun findDiscoverableProfiles(): List<CandidateProfileDbo>

    @Query(
        """
        SELECT COUNT(p) FROM CandidateProfileDbo p
        LEFT JOIN p.settings s
        WHERE p.deletedAt IS NULL
        AND s.discoverable = true
        AND s.profileVisibility <> 'PRIVATE'
        """,
    )
    fun countDiscoverableProfiles(): Long

    @EntityGraph(
        attributePaths = [
            "settings",
            "skillLinks",
            "skillLinks.skill",
            "previousRoles",
            "previousRoles.skillLinks",
            "previousRoles.skillLinks.skill",
        ],
    )
    @Query(
        """
        SELECT DISTINCT p FROM CandidateProfileDbo p
        LEFT JOIN p.settings s
        WHERE p.userId = :userId
        AND p.deletedAt IS NULL
        AND s.discoverable = true
        AND s.profileVisibility <> 'PRIVATE'
        """,
    )
    fun findDiscoverableProfileByUserId(userId: UUID): CandidateProfileDbo?
}
