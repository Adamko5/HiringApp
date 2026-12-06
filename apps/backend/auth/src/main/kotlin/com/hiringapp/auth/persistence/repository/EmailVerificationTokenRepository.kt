package com.hiringapp.auth.persistence.repository

import com.hiringapp.auth.persistence.model.EmailVerificationTokenDbo
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.util.UUID

@Repository
interface EmailVerificationTokenRepository : JpaRepository<EmailVerificationTokenDbo, UUID> {
    fun findByTokenHash(tokenHash: String): EmailVerificationTokenDbo?

    fun findByUserId(userId: UUID): EmailVerificationTokenDbo?
}