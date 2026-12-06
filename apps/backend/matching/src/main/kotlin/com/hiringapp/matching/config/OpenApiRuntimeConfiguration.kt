package com.hiringapp.matching.config

import com.hiringapp.matching.persistence.repository.CandidateReviewRepository
import com.hiringapp.matching.persistence.repository.DigestItemRepository
import com.hiringapp.matching.persistence.repository.InvitationRepository
import com.hiringapp.matching.persistence.repository.ReviewActivityRepository
import com.hiringapp.matching.persistence.repository.ReviewNoteRepository
import com.hiringapp.matching.persistence.repository.SavedCandidateRepository
import com.hiringapp.shared.web.openapi.openApiRestClientBuilder
import com.hiringapp.shared.web.openapi.openApiStub
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.context.annotation.Profile
import org.springframework.transaction.PlatformTransactionManager
import org.springframework.web.client.RestClient

@Configuration(proxyBeanMethods = false)
@Profile("openapi")
class OpenApiRuntimeConfiguration {
    @Bean
    fun candidateReviewRepository(): CandidateReviewRepository = openApiStub(CandidateReviewRepository::class.java)

    @Bean
    fun digestItemRepository(): DigestItemRepository = openApiStub(DigestItemRepository::class.java)

    @Bean
    fun invitationRepository(): InvitationRepository = openApiStub(InvitationRepository::class.java)

    @Bean
    fun reviewActivityRepository(): ReviewActivityRepository = openApiStub(ReviewActivityRepository::class.java)

    @Bean
    fun reviewNoteRepository(): ReviewNoteRepository = openApiStub(ReviewNoteRepository::class.java)

    @Bean
    fun savedCandidateRepository(): SavedCandidateRepository = openApiStub(SavedCandidateRepository::class.java)

    @Bean
    fun transactionManager(): PlatformTransactionManager = openApiStub(PlatformTransactionManager::class.java)

    @Bean
    fun restClientBuilder(): RestClient.Builder = openApiRestClientBuilder()
}
