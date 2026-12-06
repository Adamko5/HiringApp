package com.hiringapp.email.controller

import com.hiringapp.email.service.HmacTokenService
import com.hiringapp.email.service.NotificationInternalClient
import org.slf4j.LoggerFactory
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.server.ResponseStatusException
import java.util.UUID

@RestController
@RequestMapping("/api/email/unsubscribe")
class UnsubscribeController(
    private val hmacTokenService: HmacTokenService,
    private val notificationInternalClient: NotificationInternalClient,
) {
    private val log = LoggerFactory.getLogger(javaClass)

    @GetMapping
    fun unsubscribe(
        @RequestParam("token") token: String,
    ): ResponseEntity<String> {
        val userId = hmacTokenService.verifyUnsubscribeToken(token)
            ?: throw ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid or expired unsubscribe token")

        val success = notificationInternalClient.disableEmailPreferences(userId)
        if (!success) {
            log.error("Failed to disable email preferences for userId={} via notification service", userId)
        }

        log.info("User unsubscribed from email notifications userId={}", userId)
        return ResponseEntity.ok("You have been unsubscribed. You will no longer receive notification emails.")
    }
}