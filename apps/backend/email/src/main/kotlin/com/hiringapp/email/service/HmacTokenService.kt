package com.hiringapp.email.service

import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import java.util.Base64
import java.util.UUID
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

@Service
class HmacTokenService(
    @Value("\${app.email.unsubscribe-secret:\${app.auth.internal-token-secret:change-me}}") private val secret: String,
) {
    private val algorithm = "HmacSHA256"
    private val separator = "."

    fun createUnsubscribeToken(userId: UUID): String {
        val data = userId.toString()
        val signature = hmac(data)
        return Base64.getUrlEncoder().withoutPadding()
            .encodeToString("$data$separator$signature".toByteArray())
    }

    fun verifyUnsubscribeToken(token: String): UUID? {
        return try {
            val decoded = String(Base64.getUrlDecoder().decode(token))
            val parts = decoded.split(separator, limit = 2)
            if (parts.size != 2) return null
            val (userIdStr, signature) = parts
            if (signature != hmac(userIdStr)) return null
            UUID.fromString(userIdStr)
        } catch (e: Exception) {
            null
        }
    }

    private fun hmac(data: String): String {
        val mac = Mac.getInstance(algorithm)
        val keySpec = SecretKeySpec(secret.toByteArray(Charsets.UTF_8), algorithm)
        mac.init(keySpec)
        val raw = mac.doFinal(data.toByteArray(Charsets.UTF_8))
        return Base64.getUrlEncoder().withoutPadding().encodeToString(raw)
    }
}