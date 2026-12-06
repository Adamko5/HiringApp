package com.hiringapp.shared.observability

import java.util.UUID

object RequestId {
    const val HEADER_NAME: String = "X-Request-Id"
    const val MDC_KEY: String = "requestId"
    const val REQUEST_ATTRIBUTE: String = "requestId"

    private const val MAX_LENGTH: Int = 128

    fun resolve(candidate: String?): String {
        val normalized =
            candidate
                ?.trim()
                ?.takeIf(String::isNotEmpty)
                ?.take(MAX_LENGTH)

        return normalized ?: UUID.randomUUID().toString()
    }
}
