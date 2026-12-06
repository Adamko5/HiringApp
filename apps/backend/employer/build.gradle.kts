plugins {
    alias(libs.plugins.spring.boot)
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.kotlin.spring)
    alias(libs.plugins.kotlin.jpa)
    alias(libs.plugins.mappie)
}

dependencies {
    implementation(platform(libs.spring.boot.dependencies))
    developmentOnly(platform(libs.spring.boot.dependencies))
    testImplementation(platform(libs.spring.boot.dependencies))

    implementation(projects.shared)

    implementation(libs.bundles.service.core)
    implementation(libs.bundles.service.persistence)
    implementation(libs.bundles.auth.security)
    implementation(libs.mappie.api)

    runtimeOnly(libs.postgresql)
    runtimeOnly(libs.flyway.database.postgresql)
    testImplementation(libs.bundles.service.testing)
    testImplementation(libs.spring.security.test)
    testImplementation("org.mockito.kotlin:mockito-kotlin:5.4.0")
}
