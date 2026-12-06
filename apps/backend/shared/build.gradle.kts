plugins {
    `java-library`
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.kotlin.spring)
}

java {
    withSourcesJar()
}

dependencies {
    api(platform(libs.spring.boot.dependencies))
    api(libs.spring.context)
    api(libs.spring.web)
    api(libs.jakarta.servlet.api)
    api(libs.spring.security.core)
    api(libs.spring.security.config)
    api(libs.spring.security.web)

    implementation(libs.slf4j.api)
    compileOnly(libs.springdoc.openapi.starter.common)
    compileOnly(libs.swagger.models.jakarta)

    testImplementation(libs.kotlin.test)
}
