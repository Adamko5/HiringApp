package com.hiringapp.email.persistence.model

enum class OutboxStatus {
    PENDING,
    SENDING,
    SENT,
    FAILED,
    DELIVERED,
    BOUNCED,
    COMPLAINED,
    OPENED,
    CLICKED
}