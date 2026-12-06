package com.hiringapp.notification.config

import com.hiringapp.notification.persistence.repository.NotificationPreferenceRepository
import com.hiringapp.notification.persistence.repository.NotificationRepository
import com.hiringapp.shared.web.openapi.openApiStub
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.context.annotation.Profile

@Configuration(proxyBeanMethods = false)
@Profile("openapi")
class OpenApiRuntimeConfiguration {
    @Bean
    fun notificationRepository(): NotificationRepository = openApiStub(NotificationRepository::class.java)

    @Bean
    fun notificationPreferenceRepository(): NotificationPreferenceRepository =
        openApiStub(NotificationPreferenceRepository::class.java)
}
