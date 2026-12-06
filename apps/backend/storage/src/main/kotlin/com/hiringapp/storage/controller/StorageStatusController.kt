package com.hiringapp.storage.controller

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/storage")
class StorageStatusController {
    @GetMapping("/status")
    fun status(): StorageStatusResponse =
        StorageStatusResponse(
            service = "storage",
            status = "BOOTSTRAP_READY",
        )
}

data class StorageStatusResponse(
    val service: String,
    val status: String,
)
