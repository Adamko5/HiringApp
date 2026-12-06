package com.hiringapp.email.template

interface EmailTemplateRenderer {
    data class RenderedEmail(
        val subject: String,
        val htmlBody: String,
        val textBody: String?,
    )

    fun render(templateName: String, variables: Map<String, Any>): RenderedEmail
}

class TemplateNotFoundException(templateName: String) :
    RuntimeException("Email template not found: $templateName")