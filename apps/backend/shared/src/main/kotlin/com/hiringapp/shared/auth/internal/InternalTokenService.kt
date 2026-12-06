package com.hiringapp.shared.auth.internal

import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.databind.node.ObjectNode
import com.hiringapp.shared.auth.RoleCode
import com.hiringapp.shared.auth.UserAccountStatus
import org.slf4j.LoggerFactory
import java.security.MessageDigest
import java.time.Clock
import java.time.Duration
import java.time.Instant
import java.util.Base64
import java.util.UUID
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

/**
 * Creates and validates HMAC-signed internal tokens that the gateway issues to
 * downstream services.  The token contains the authenticated principal's identity
 * and role set, protected by a shared secret.
 *
 * Token format (JWT-like):
 * `base64url(json-header).base64url(json-payload).base64url(hmac-signature)`
 *
 * - **header**: `{"alg":"HS256","typ":"HiringApp-internal"}`
 * - **payload**: `{"uid":"…","em":"…","dn":"…","ro":"…","st":"…","exp":…}`
 * - **signature**: HMAC-SHA256 of `header.payload` using the shared secret
 */
class InternalTokenService(
    private val secret: String,
    private val tokenTtl: Duration = Duration.ofMinutes(5),
    private val clock: Clock = Clock.systemUTC(),
) {
    private val log = LoggerFactory.getLogger(javaClass)
    private val macAlgorithm = "HmacSHA256"
    private val headerB64 = Base64.getUrlEncoder()
        .withoutPadding()
        .encodeToString(HEADER_JSON.toByteBytes())

    private val json = ObjectMapper()
    private val urlEncoder: Base64.Encoder = Base64.getUrlEncoder().withoutPadding()
    private val urlDecoder: Base64.Decoder = Base64.getUrlDecoder()

    /**
     * Creates a signed internal token for the given authenticated user.
     */
    fun createToken(
        userId: UUID,
        email: String,
        displayName: String,
        roles: Set<RoleCode>,
        status: UserAccountStatus,
    ): String {
        val now = clock.instant()
        val expiresAt = now.plus(tokenTtl)

        val payload = createPayloadNode(userId, email, displayName, roles, status, expiresAt)
        val payloadB64 = urlEncoder.encodeToString(json.writeValueAsBytes(payload))
        val signatureInput = "$headerB64.$payloadB64"
        val signature = hmacSha256(signatureInput, secret)
        val signatureB64 = urlEncoder.encodeToString(signature)

        return "$headerB64.$payloadB64.$signatureB64"
    }

    /**
     * Validates and parses an internal token.
     * @return [InternalToken] if the token is valid and not expired, or `null` if invalid/expired.
     */
    fun validateToken(rawToken: String): InternalToken? {
        log.debug("Validating internal token (first 50 chars): {}", rawToken.take(50))
        val result = runCatching {
            val parts = rawToken.split(".")
            if (parts.size != 3) {
                log.warn("Token has {} parts instead of 3", parts.size)
                return@runCatching null
            }

            val (headerPart, payloadPart, signaturePart) = parts
            log.debug("Token header part: {}, payload part (first 30): {}", headerPart, payloadPart.take(30))

            // Verify signature
            val signatureInput = "$headerPart.$payloadPart"
            val expectedSignature = hmacSha256(signatureInput, secret)
            val providedSignature = urlDecoder.decode(signaturePart)

            if (!MessageDigest.isEqual(expectedSignature, providedSignature)) {
                log.warn("Token signature mismatch: expected={}, provided={}",
                    Base64.getUrlEncoder().withoutPadding().encodeToString(expectedSignature).take(20),
                    Base64.getUrlEncoder().withoutPadding().encodeToString(providedSignature).take(20))
                return@runCatching null
            }

            // Decode and parse the payload
            val payloadBytes = urlDecoder.decode(payloadPart)
            val payload = json.readTree(payloadBytes) as? ObjectNode
            if (payload == null) {
                log.warn("Token payload is not a valid JSON object")
                return@runCatching null
            }

            // Check expiration
            val exp = payload.get("exp")?.asLong() ?: return@runCatching null.also {
                log.warn("Token payload missing 'exp' field")
            }
            val now = clock.instant()
            val expInstant = Instant.ofEpochSecond(exp)
            if (expInstant.isBefore(now)) {
                log.warn("Token expired: exp={}, now={}", expInstant, now)
                return@runCatching null
            }

            InternalToken(
                userId = UUID.fromString(payload.get("uid").asText()),
                email = payload.get("em").asText(),
                displayName = payload.get("dn").asText(),
                roles = payload.get("ro").asText()
                    .split(",")
                    .map { it.trim() }
                    .filter { it.isNotEmpty() }
                    .map { RoleCode.valueOf(it) }
                    .toSet(),
                status = UserAccountStatus.valueOf(payload.get("st").asText()),
            )
        }
        val token = result.getOrNull()
        if (token == null) {
            log.warn("Token validation returned null (exception={})", result.exceptionOrNull()?.message)
        }
        return token
    }

    // ---- internal helpers ----

    private fun createPayloadNode(
        userId: UUID,
        email: String,
        displayName: String,
        roles: Set<RoleCode>,
        status: UserAccountStatus,
        expiresAt: Instant,
    ): ObjectNode {
        val rolesString = roles.sortedBy(RoleCode::name).joinToString(",") { it.name }
        val node = json.createObjectNode()
        node.put("uid", userId.toString())
        node.put("em", email)
        node.put("dn", displayName)
        node.put("ro", rolesString)
        node.put("st", status.name)
        node.put("exp", expiresAt.epochSecond)
        return node
    }

    private fun hmacSha256(input: String, secret: String): ByteArray {
        val key = SecretKeySpec(secret.toByteBytes(), macAlgorithm)
        val mac = Mac.getInstance(macAlgorithm)
        mac.init(key)
        return mac.doFinal(input.toByteBytes())
    }

    private fun String.toByteBytes(): ByteArray = toByteArray(Charsets.UTF_8)

    private companion object {
        private val HEADER_JSON = """{"alg":"HS256","typ":"HiringApp-internal"}"""
    }
}
