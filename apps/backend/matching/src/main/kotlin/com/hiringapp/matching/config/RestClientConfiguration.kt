package com.hiringapp.matching.config

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.context.annotation.Profile
import org.springframework.web.client.RestClient

@Configuration(proxyBeanMethods = false)
@Profile("!openapi")
class RestClientConfiguration {
    @Bean
    fun restClientBuilder(): RestClient.Builder = RestClient.builder()
}
