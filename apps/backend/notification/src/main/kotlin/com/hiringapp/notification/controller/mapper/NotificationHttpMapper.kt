package com.hiringapp.notification.controller.mapper

import com.hiringapp.notification.controller.response.NotificationPreferenceResponse
import com.hiringapp.notification.controller.response.NotificationResponse
import com.hiringapp.notification.persistence.model.NotificationDbo
import com.hiringapp.notification.service.NotificationService
import org.springframework.stereotype.Component
import tech.mappie.api.ObjectMappie

@Component
class NotificationHttpMapper {
    fun toResponse(notification: NotificationDbo): NotificationResponse = NotificationResponseMapper.map(notification)

    fun toPreferenceResponse(preference: NotificationService.NotificationPreference): NotificationPreferenceResponse =
        NotificationPreferenceResponseMapper.map(preference)

    private object NotificationResponseMapper : ObjectMappie<NotificationDbo, NotificationResponse>() {
        override fun map(from: NotificationDbo): NotificationResponse =
            mapping {
                to::id fromPropertyNotNull from::id
            }
    }

    private object NotificationPreferenceResponseMapper :
        ObjectMappie<NotificationService.NotificationPreference, NotificationPreferenceResponse>() {
        override fun map(from: NotificationService.NotificationPreference): NotificationPreferenceResponse = mapping {}
    }
}
