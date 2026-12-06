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
@Table(name = "company_employers")
@IdClass(CompanyEmployerId::class)
class CompanyEmployerDbo protected constructor() {
    @Id
    @Column(name = "company_id", nullable = false)
    lateinit var companyId: UUID
        protected set

    @Id
    @Column(name = "employer_user_id", nullable = false)
    lateinit var employerUserId: UUID
        protected set

    @Column(nullable = false, length = 40)
    lateinit var role: String
        protected set

    @Column(name = "joined_at", nullable = false, updatable = false)
    lateinit var joinedAt: Instant
        protected set

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id", insertable = false, updatable = false)
    lateinit var company: CompanyDbo
        protected set

    constructor(
        companyId: UUID,
        employerUserId: UUID,
        role: String,
    ) : this() {
        this.companyId = companyId
        this.employerUserId = employerUserId
        this.role = role
    }

    @PrePersist
    fun onCreate() {
        if (!::joinedAt.isInitialized) {
            joinedAt = Instant.now()
        }
    }
}

data class CompanyEmployerId(
    val companyId: UUID = UUID(0, 0),
    val employerUserId: UUID = UUID(0, 0),
)
