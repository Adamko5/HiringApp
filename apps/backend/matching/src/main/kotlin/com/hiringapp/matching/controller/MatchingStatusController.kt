package com.hiringapp.matching.controller

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/matching")
class MatchingStatusController {
    @GetMapping("/status")
    fun status(): MatchingStatusResponse =
        MatchingStatusResponse(
            service = "matching",
            status = "BOOTSTRAP_READY",
        )
}

data class MatchingStatusResponse(
    val service: String,
    val status: String,
)
