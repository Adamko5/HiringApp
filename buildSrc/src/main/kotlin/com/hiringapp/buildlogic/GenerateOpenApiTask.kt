package com.hiringapp.buildlogic

import java.io.File
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.time.Duration
import java.util.concurrent.TimeUnit
import kotlin.concurrent.thread
import org.gradle.api.DefaultTask
import org.gradle.api.GradleException
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.provider.Property
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.InputFile
import org.gradle.api.tasks.OutputFile
import org.gradle.api.tasks.TaskAction

abstract class GenerateOpenApiTask : DefaultTask() {
    @get:InputFile
    abstract val bootJarFile: RegularFileProperty

    @get:OutputFile
    abstract val outputFile: RegularFileProperty

    @get:Input
    abstract val applicationName: Property<String>

    @get:Input
    abstract val activeProfile: Property<String>

    @get:Input
    abstract val workingDirectory: Property<String>

    @TaskAction
    fun generate() {
        val jarFile = bootJarFile.get().asFile
        val output = outputFile.get().asFile
        output.parentFile.mkdirs()

        val javaExecutable = javaExecutable()
        val processOutput = StringBuilder()
        val process =
            ProcessBuilder(
                javaExecutable.absolutePath,
                "-jar",
                jarFile.absolutePath,
                "--spring.profiles.active=${activeProfile.get()}",
                "--server.port=0",
                "--spring.docker.compose.enabled=false",
                "--spring.main.banner-mode=off",
                "--logging.level.root=INFO",
            ).directory(File(workingDirectory.get()))
                .redirectErrorStream(true)
                .start()

        val outputReader =
            thread(
                start = true,
                isDaemon = true,
                name = "${applicationName.get()}-openapi-log-reader",
            ) {
                process.inputStream.bufferedReader().useLines { lines ->
                    lines.forEach { line ->
                        synchronized(processOutput) {
                            processOutput.appendLine(line)
                        }
                    }
                }
            }

        try {
            val specification =
                normalizeSpecification(
                    waitForSpecification(process = process, processOutput = processOutput),
                )
            output.writeText(specification)
            logger.lifecycle("Generated OpenAPI for ${applicationName.get()} -> ${output.absolutePath}")
        } finally {
            stopProcess(process)
            outputReader.join(1_000)
        }
    }

    private fun waitForSpecification(
        process: Process,
        processOutput: StringBuilder,
    ): String {
        val deadline = System.nanoTime() + Duration.ofSeconds(90).toNanos()
        val client =
            HttpClient
                .newBuilder()
                .connectTimeout(Duration.ofSeconds(2))
                .build()
        var lastFailure: String? = "Application has not reported a listening port yet."

        while (System.nanoTime() < deadline) {
            if (!process.isAlive) {
                val logs = synchronized(processOutput) { processOutput.toString() }
                throw GradleException(
                    "OpenAPI generation failed for ${applicationName.get()}: application exited before the spec became available.\n$logs",
                )
            }

            val requestUrl =
                findStartedPort(processOutput)
                    ?.let { port -> URI("http://127.0.0.1:$port/v3/api-docs.yaml") }

            if (requestUrl != null) {
                try {
                    val response =
                        client.send(
                            HttpRequest
                                .newBuilder(requestUrl)
                                .GET()
                                .timeout(Duration.ofSeconds(5))
                                .build(),
                            HttpResponse.BodyHandlers.ofString(),
                        )

                    if (response.statusCode() == 200 && response.body().isNotBlank()) {
                        return response.body()
                    }

                    lastFailure = "Received HTTP ${response.statusCode()} from $requestUrl"
                } catch (exception: Exception) {
                    lastFailure = exception.message ?: exception::class.qualifiedName ?: "Unknown error"
                }
            }

            Thread.sleep(500)
        }

        val logs = synchronized(processOutput) { processOutput.toString() }
        val requestUrl =
            findStartedPort(processOutput)
                ?.let { port -> URI("http://127.0.0.1:$port/v3/api-docs.yaml") }
                ?: URI("http://127.0.0.1:<dynamic>/v3/api-docs.yaml")
        throw GradleException(
            "Timed out waiting for ${applicationName.get()} OpenAPI at $requestUrl. Last failure: $lastFailure\n$logs",
        )
    }

    private fun findStartedPort(processOutput: StringBuilder): Int? {
        val logs = synchronized(processOutput) { processOutput.toString() }
        return STARTED_PORT_PATTERN.find(logs)?.groupValues?.get(1)?.toInt()
    }

    private fun stopProcess(process: Process) {
        if (!process.isAlive) {
            return
        }

        process.destroy()

        if (!process.waitFor(10, TimeUnit.SECONDS)) {
            process.destroyForcibly()
            process.waitFor(10, TimeUnit.SECONDS)
        }
    }

    private fun normalizeSpecification(specification: String): String {
        val normalizedLines = mutableListOf<String>()
        var skippingServers = false

        specification.lineSequence().forEach { line ->
            if (!skippingServers && line == "servers:") {
                skippingServers = true
                return@forEach
            }

            if (skippingServers && TOP_LEVEL_KEY_PATTERN.matches(line)) {
                skippingServers = false
            }

            if (!skippingServers) {
                normalizedLines += line
            }
        }

        return normalizedLines.joinToString(separator = "\n").trimEnd() + "\n"
    }

    private fun javaExecutable(): File {
        val javaHome = File(System.getProperty("java.home"))
        val binaryName = if (System.getProperty("os.name").startsWith("Windows")) "java.exe" else "java"
        return javaHome.resolve("bin").resolve(binaryName)
    }

    companion object {
        private val STARTED_PORT_PATTERN: Regex = Regex("""(?i)\bstarted on port(?:\(s\))?\s+(\d+)\b""")
        private val TOP_LEVEL_KEY_PATTERN: Regex = Regex("""^[^\s-][^:]*:$""")
    }
}
