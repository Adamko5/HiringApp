package com.hiringapp.employer.persistence.model.job

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import jakarta.persistence.Id
import jakarta.persistence.IdClass
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.PrePersist
import jakarta.persistence.Table
import java.time.Instant
import java.util.UUID

@Entity
@Table(name = "job_managers")
@IdClass(JobManagerId::class)
class JobManagerDbo protected constructor() {
    @Id
    @Column(name = "job_id", nullable = false)
    lateinit var jobId: UUID
        protected set

    @Id
    @Column(name = "employer_user_id", nullable = false)
    lateinit var employerUserId: UUID
        protected set

    @Column(name = "assigned_at", nullable = false, updatable = false)
    lateinit var assignedAt: Instant
        protected set

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "job_id", insertable = false, updatable = false)
    lateinit var job: JobDbo
        protected set

    constructor(
        jobId: UUID,
        employerUserId: UUID,
    ) : this() {
        this.jobId = jobId
        this.employerUserId = employerUserId
    }

    @PrePersist
    fun onCreate() {
        if (!::assignedAt.isInitialized) {
            assignedAt = Instant.now()
        }
    }
}

data class JobManagerId(
    val jobId: UUID = UUID(0, 0),
    val employerUserId: UUID = UUID(0, 0),
)
