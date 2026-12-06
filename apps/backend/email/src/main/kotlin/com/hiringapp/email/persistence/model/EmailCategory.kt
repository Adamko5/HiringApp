package com.hiringapp.email.persistence.model

enum class EmailCategory {
    /**
     * Operational emails that always send regardless of notification preferences.
     * Examples: invite, password reset, email verification.
     */
    TRANSACTIONAL,

    /**
     * Emails triggered by app notifications. Respect per-notification-type EMAIL
     * preferences. Users can unsubscribe from these without affecting transactional
     * delivery.
     */
    NOTIFICATION,
}