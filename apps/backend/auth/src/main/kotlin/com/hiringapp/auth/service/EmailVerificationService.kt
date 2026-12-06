package com.hiringapp.auth.service

import com.hiringapp.auth.exception.VerificationTokenException
import com.hiringapp.auth.persistence.model.EmailVerificationTokenDbo
import com.hiringapp.auth.persistence.repository.EmailVerificationTokenRepository
import com.hiringapp.auth.persistence.repository.UserAccountRepository
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.nio.charset.StandardCharsets
import java.security.MessageDigest
import java.security.SecureRandom
import java.time.Instant
import java.time.temporal.ChronoUnit
import java.util.Base64
import java.util.UUID

@Service
class EmailVerificationService(
    private val tokenRepository: EmailVerificationTokenRepository,
    private val userAccountRepository: UserAccountRepository,
    private val emailClient: EmailInternalClient,
    @Value("\${app.frontend.base-url}") private val frontendBaseUrl: String,
) {
    private val log = LoggerFactory.getLogger(javaClass)
    private val secureRandom = SecureRandom()

    companion object {
        private const val VERIFICATION_LINK_TTL_DAYS = 3L
    }

    @Transactional
    fun sendVerificationEmail(userId: UUID, userEmail: String, displayName: String) {
        // Invalidate any existing token for this user
        tokenRepository.findByUserId(userId)?.let { tokenRepository.delete(it) }

        val rawToken = generateRawToken()
        val tokenHash = sha256(rawToken)

        val verificationToken =
            EmailVerificationTokenDbo(
                id = UUID.randomUUID(),
                userId = userId,
                tokenHash = tokenHash,
                expiresAt = Instant.now().plus(VERIFICATION_LINK_TTL_DAYS, ChronoUnit.DAYS),
            )
        tokenRepository.save(verificationToken)

        val verifyUrl = "$frontendBaseUrl/verify-email?token=$rawToken"

        log.info("Sending verification email to userId={} email={}", userId, userEmail)

        emailClient.sendTemplate(
            actorUserId = userId,
            actorEmail = userEmail,
            to = userEmail,
            toUserId = userId,
            templateName = "email_verification",
            templateVariables = mapOf(
                "subject" to "Verify your email address",
                "displayName" to displayName,
                "verifyUrl" to verifyUrl,
                "expiresInHours" to (VERIFICATION_LINK_TTL_DAYS * 24),
            ),
            dedupeKey = "verify-email-${userId}",
            category = "TRANSACTIONAL",
        )

        log.info("Verification email enqueued for userId={}", userId)
    }

    @Transactional
    fun verifyEmail(rawToken: String) {
        val tokenHash = sha256(rawToken)
        val token = tokenRepository.findByTokenHash(tokenHash)
            ?: throw VerificationTokenException("Invalid or expired verification token")

        if (token.verifiedAt != null) {
            log.info("Token already verified for userId={}", token.userId)
            return
        }

        if (Instant.now().isAfter(token.expiresAt)) {
            throw VerificationTokenException("Verification token has expired")
        }

        token.markVerified()
        tokenRepository.save(token)

        val user = userAccountRepository.findById(token.userId).orElse(null)
        if (user != null) {
            user.markEmailVerified()
            userAccountRepository.save(user)
        }

        log.info("Email verified for userId={}", token.userId)
    }

    private fun generateRawToken(): String {
        val bytes = ByteArray(32)
        secureRandom.nextBytes(bytes)
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes)
    }

    private fun sha256(raw: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val hashBytes = digest.digest(raw.toByteArray(StandardCharsets.UTF_8))
        return hashBytes.joinToString("") { "%02x".format(it) }
    }
}