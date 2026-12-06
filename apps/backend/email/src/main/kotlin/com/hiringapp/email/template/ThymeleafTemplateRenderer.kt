package com.hiringapp.email.template

import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component
import org.thymeleaf.TemplateEngine
import org.thymeleaf.context.Context

@Component
class ThymeleafTemplateRenderer(
    private val templateEngine: TemplateEngine,
) : EmailTemplateRenderer {

    private val log = LoggerFactory.getLogger(javaClass)

    override fun render(templateName: String, variables: Map<String, Any>): EmailTemplateRenderer.RenderedEmail {
        val ctx = Context().apply { variables.forEach { (k, v) -> setVariable(k, v) } }

        return try {
            val htmlBody = templateEngine.process("email/$templateName", ctx)
            val textBody = try {
                templateEngine.process("email/$templateName.txt", ctx)
            } catch (_: Exception) {
                null
            }
            EmailTemplateRenderer.RenderedEmail(
                subject = ctx.getVariable("subject")?.toString() ?: "HiringApp",
                htmlBody = htmlBody,
                textBody = textBody,
            )
        } catch (e: Exception) {
            log.error("Template render failed template={}", templateName, e)
            throw TemplateNotFoundException(templateName)
        }
    }
}