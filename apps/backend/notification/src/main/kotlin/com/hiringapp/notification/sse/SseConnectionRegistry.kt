package com.hiringapp.notification.sse

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.stereotype.Component
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter
import java.io.IOException
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CopyOnWriteArrayList

@Component
class SseConnectionRegistry(
    private val objectMapper: ObjectMapper,
) {
    private val connections: MutableMap<UUID, MutableList<SseEmitter>> = ConcurrentHashMap()

    fun register(
        userId: UUID,
        emitter: SseEmitter,
    ) {
        val userEmitters = connections.computeIfAbsent(userId) { CopyOnWriteArrayList() }
        userEmitters.add(emitter)

        emitter.onCompletion { removeEmitter(userId, emitter) }
        emitter.onTimeout { removeEmitter(userId, emitter) }
        emitter.onError { removeEmitter(userId, emitter) }
    }

    fun publish(
        userId: UUID,
        event: NotificationEvent,
    ) {
        val userEmitters = connections[userId] ?: return
        val deadEmitters = mutableListOf<SseEmitter>()

        for (emitter in userEmitters) {
            try {
                when (event) {
                    is NotificationEvent.NewNotification -> {
                        val json =
                            objectMapper.writeValueAsString(
                                mapOf(
                                    "type" to "new_notification",
                                    "notification" to event.notification,
                                ),
                            )
                        emitter.send(SseEmitter.event().name("notification").data(json))
                    }

                    is NotificationEvent.UnreadCountChanged -> {
                        val json =
                            objectMapper.writeValueAsString(
                                mapOf(
                                    "type" to "unread_count",
                                    "count" to event.count,
                                ),
                            )
                        emitter.send(SseEmitter.event().name("unread_count").data(json))
                    }

                    is NotificationEvent.Heartbeat -> {
                        emitter.send(SseEmitter.event().name("heartbeat").data("{}"))
                    }
                }
            } catch (e: IOException) {
                deadEmitters.add(emitter)
            }
        }

        if (deadEmitters.isNotEmpty()) {
            userEmitters.removeAll(deadEmitters)
            if (userEmitters.isEmpty()) {
                connections.remove(userId)
            }
        }
    }

    fun publishHeartbeat() {
        for ((userId, userEmitters) in connections.entries) {
            val deadEmitters = mutableListOf<SseEmitter>()
            for (emitter in userEmitters) {
                try {
                    emitter.send(SseEmitter.event().name("heartbeat").data("{}"))
                } catch (_: IOException) {
                    deadEmitters.add(emitter)
                }
            }
            if (deadEmitters.isNotEmpty()) {
                userEmitters.removeAll(deadEmitters)
                if (userEmitters.isEmpty()) {
                    connections.remove(userId)
                }
            }
        }
    }

    private fun removeEmitter(
        userId: UUID,
        emitter: SseEmitter,
    ) {
        val userEmitters = connections[userId] ?: return
        userEmitters.remove(emitter)
        if (userEmitters.isEmpty()) {
            connections.remove(userId)
        }
    }
}
