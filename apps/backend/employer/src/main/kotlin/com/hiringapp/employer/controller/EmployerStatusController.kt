package com.hiringapp.employer.controller

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/employer")
class EmployerStatusController {
    @GetMapping("/status")
    fun status(): EmployerStatusResponse =
        EmployerStatusResponse(
            service = "employer",
            status = "BOOTSTRAP_READY",
        )
}

data class EmployerStatusResponse(
    val service: String,
    val status: String,
)
