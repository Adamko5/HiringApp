package com.hiringapp.notification.sse

import org.springframework.context.annotation.Profile
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component

@Component
@Profile("!openapi")
class SseHeartbeatScheduler(
    private val sseConnectionRegistry: SseConnectionRegistry,
) {
    @Scheduled(fixedRateString = "\${app.sse.heartbeat-interval-ms:30000}")
    fun sendHeartbeats() {
        sseConnectionRegistry.publishHeartbeat()
    }
}
