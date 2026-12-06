package com.hiringapp.candidate.controller

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/candidate")
class CandidateStatusController {
    @GetMapping("/status")
    fun status(): CandidateStatusResponse =
        CandidateStatusResponse(
            service = "candidate",
            status = "BOOTSTRAP_READY",
        )
}

data class CandidateStatusResponse(
    val service: String,
    val status: String,
)
