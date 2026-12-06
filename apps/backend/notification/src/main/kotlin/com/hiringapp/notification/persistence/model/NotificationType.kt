package com.hiringapp.notification.persistence.model

enum class NotificationType(
    val type: String,
    val defaultEnabled: Boolean = true,
    val mandatory: Boolean = false,
) {
    COMPANY_INVITE_ACCEPTED("COMPANY_INVITE_ACCEPTED"),
    CANDIDATE_SAVED_YOU("CANDIDATE_SAVED_YOU"),
    NEW_MATCH("NEW_MATCH"),
    MESSAGE_RECEIVED("MESSAGE_RECEIVED"),
    APPLICATION_STATUS_CHANGE("APPLICATION_STATUS_CHANGE", mandatory = true),
    CANDIDATE_SHOWED_INTEREST("CANDIDATE_SHOWED_INTEREST"),
    JOB_INVITATION_RECEIVED("JOB_INVITATION_RECEIVED"),
    CANDIDATE_REVIEW_ASSIGNED("CANDIDATE_REVIEW_ASSIGNED"),
    ;

    companion object {
        private val map = entries.associateBy { it.type }

        fun fromType(type: String): NotificationType? = map[type]
    }
}
