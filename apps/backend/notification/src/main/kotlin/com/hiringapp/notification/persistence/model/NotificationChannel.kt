package com.hiringapp.notification.persistence.model

enum class NotificationChannel(
    val channel: String,
) {
    IN_APP("IN_APP"),
    EMAIL("EMAIL"),
    PUSH("PUSH"),
    SMS("SMS"),
    ;

    companion object {
        private val map = entries.associateBy { it.channel }

        fun fromChannel(channel: String): NotificationChannel? = map[channel]
    }
}
