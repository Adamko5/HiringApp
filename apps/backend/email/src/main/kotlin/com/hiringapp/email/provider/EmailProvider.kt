package com.hiringapp.email.provider

interface EmailProvider {
    data class SendRequest(
        val to: String,
        val subject: String,
        val htmlBody: String,
        val textBody: String? = null,
        val headers: Map<String, String> = emptyMap(),
    )

    data class SendResult(
        val providerMessageId: String,
        val status: String, // "queued" | "sent" | "rejected"
    )

    /**
     * @throws EmailProviderException on unrecoverable provider-side error
     * @return SendResult with the provider-assigned message id
     */
    fun send(request: SendRequest): SendResult
}

class EmailProviderException(message: String, cause: Throwable? = null) : RuntimeException(message, cause)