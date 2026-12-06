package com.hiringapp.shared.auth.internal

/**
 * HTTP header constants for the internal token relay mechanism.
 */
object InternalTokenHeaders {
    /**
     * The header that the gateway sets on forwarded downstream requests.
     * Downstream services read and validate this header to authenticate the caller.
     */
    const val INTERNAL_TOKEN: String = "X-HiringApp-Internal-Token"
}
