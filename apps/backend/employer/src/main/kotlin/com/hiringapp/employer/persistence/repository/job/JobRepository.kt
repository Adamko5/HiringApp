package com.hiringapp.employer.persistence.repository.job

import com.hiringapp.employer.persistence.model.job.JobDbo
import org.springframework.data.jpa.repository.EntityGraph
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import java.util.UUID

interface JobRepository : JpaRepository<JobDbo, UUID> {
    @EntityGraph(attributePaths = ["company", "jobSkills"])
    fun findWithDetailsById(id: UUID): JobDbo?

    @EntityGraph(attributePaths = ["company", "jobSkills"])
    @Query(
        """
        SELECT j FROM JobDbo j
        WHERE j.companyId IN :companyIds
        AND j.status <> 'ARCHIVED'
        ORDER BY j.updatedAt DESC
        """,
    )
    fun findActiveByCompanyIds(
        @Param("companyIds") companyIds: List<UUID>,
    ): List<JobDbo>

    @EntityGraph(attributePaths = ["company", "jobSkills"])
    @Query(
        """
        SELECT j FROM JobDbo j
        WHERE j.companyId IN :companyIds
        AND j.status = 'PUBLISHED'
        ORDER BY j.updatedAt DESC
        """,
    )
    fun findPublishedByCompanyIds(
        @Param("companyIds") companyIds: List<UUID>,
    ): List<JobDbo>

    @EntityGraph(attributePaths = ["company", "jobSkills"])
    @Query(
        """
        SELECT j FROM JobDbo j
        WHERE j.companyId IN :companyIds
        AND j.status = 'DRAFT'
        ORDER BY j.updatedAt DESC
        """,
    )
    fun findDraftsByCompanyIds(
        @Param("companyIds") companyIds: List<UUID>,
    ): List<JobDbo>

    @EntityGraph(attributePaths = ["company", "jobSkills"])
    @Query(
        """
        SELECT j FROM JobDbo j
        WHERE j.companyId IN :companyIds
        ORDER BY j.updatedAt DESC
        """,
    )
    fun findAllByCompanyIds(
        @Param("companyIds") companyIds: List<UUID>,
    ): List<JobDbo>

    @EntityGraph(attributePaths = ["company", "jobSkills"])
    @Query(
        """
        SELECT j FROM JobDbo j
        WHERE j.companyId IN :companyIds
        AND j.id = :jobId
        """,
    )
    fun findByCompanyIdsAndId(
        @Param("companyIds") companyIds: List<UUID>,
        @Param("jobId") jobId: UUID,
    ): JobDbo?
}
