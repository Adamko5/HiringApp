rootProject.name = "HiringApp"

enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

pluginManagement {
    repositories {
        gradlePluginPortal()
        mavenCentral()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)

    repositories {
        mavenCentral()
    }
}

include(":gateway", ":auth", ":candidate", ":employer", ":matching", ":notification", ":email", ":storage", ":shared")

project(":gateway").projectDir = file("apps/backend/gateway")
project(":auth").projectDir = file("apps/backend/auth")
project(":candidate").projectDir = file("apps/backend/candidate")
project(":employer").projectDir = file("apps/backend/employer")
project(":matching").projectDir = file("apps/backend/matching")
project(":notification").projectDir = file("apps/backend/notification")
project(":email").projectDir = file("apps/backend/email")
project(":storage").projectDir = file("apps/backend/storage")
project(":shared").projectDir = file("apps/backend/shared")
