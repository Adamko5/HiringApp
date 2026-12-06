plugins {
    alias(libs.plugins.spring.boot)
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.kotlin.spring)
}

dependencies {
    implementation(platform(libs.spring.boot.dependencies))
    implementation(platform(libs.spring.cloud.dependencies))
    implementation(projects.shared)

    implementation(libs.bundles.gateway.core)

    testImplementation(platform(libs.spring.boot.dependencies))
    testImplementation(platform(libs.spring.cloud.dependencies))
    testImplementation(libs.bundles.service.testing)
}
