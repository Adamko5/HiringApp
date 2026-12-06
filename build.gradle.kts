import com.diffplug.gradle.spotless.SpotlessExtension
import com.hiringapp.buildlogic.GenerateOpenApiTask
import org.gradle.api.plugins.JavaPluginExtension
import org.gradle.api.tasks.Exec
import org.gradle.api.tasks.testing.Test
import org.jetbrains.kotlin.gradle.dsl.KotlinJvmProjectExtension
import org.springframework.boot.gradle.tasks.bundling.BootJar

plugins {
    alias(libs.plugins.spotless)
    alias(libs.plugins.kotlin.jvm) apply false
    alias(libs.plugins.kotlin.spring) apply false
    alias(libs.plugins.kotlin.jpa) apply false
    alias(libs.plugins.spring.boot) apply false
    alias(libs.plugins.mappie) apply false
}

val ktlintVersion = libs.versions.ktlint.get()
val openApiServiceProjects = listOf(":auth", ":candidate", ":employer", ":matching", ":notification", ":storage", ":gateway")
val pnpmExecutable = if (System.getProperty("os.name").startsWith("Windows", ignoreCase = true)) "pnpm.cmd" else "pnpm"

spotless {
    kotlinGradle {
        target("*.gradle.kts")
        ktlint(ktlintVersion)
    }
}

subprojects {
    apply(plugin = "com.diffplug.spotless")

    plugins.withId("java") {
        extensions.configure<JavaPluginExtension> {
            toolchain {
                languageVersion.set(JavaLanguageVersion.of(25))
            }
        }
    }

    plugins.withId("org.jetbrains.kotlin.jvm") {
        extensions.configure<KotlinJvmProjectExtension> {
            jvmToolchain(25)
        }
    }

    extensions.configure<SpotlessExtension> {
        kotlin {
            target("src/**/*.kt")
            ktlint(ktlintVersion)
        }

        kotlinGradle {
            target("build.gradle.kts")
            ktlint(ktlintVersion)
        }
    }

    tasks.withType<Test>().configureEach {
        useJUnitPlatform()
    }

    plugins.withId("org.springframework.boot") {
        tasks.register<GenerateOpenApiTask>("generateOpenapi") {
            group = "openapi"
            description = "Generates the OpenAPI YAML specification for ${project.name}."
            dependsOn(tasks.named("bootJar"))
            val bootJar = tasks.named<BootJar>("bootJar")
            bootJarFile.set(bootJar.flatMap { task -> task.archiveFile })
            outputFile.set(rootProject.layout.projectDirectory.file(".openapi/${project.name}.openapi.yaml"))
            applicationName.set(project.name)
            activeProfile.set("openapi")
            workingDirectory.set(rootProject.layout.projectDirectory.asFile.absolutePath)
        }
    }
}

tasks.register("generateOpenapi") {
    group = "openapi"
    description = "Generates OpenAPI YAML specifications for all backend services."
    dependsOn(openApiServiceProjects.map { projectPath -> "$projectPath:generateOpenapi" })
}

tasks.register<Exec>("generateWebClients") {
    group = "openapi"
    description = "Generates frontend web clients from the backend OpenAPI specifications."
    dependsOn("generateOpenapi")
    workingDir = layout.projectDirectory.dir("apps/frontend").asFile
    commandLine(pnpmExecutable, "run", "generate:api")
}
