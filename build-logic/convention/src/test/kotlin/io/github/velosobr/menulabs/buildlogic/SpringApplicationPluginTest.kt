package io.github.velosobr.menulabs.buildlogic

import org.gradle.testkit.runner.GradleRunner
import org.gradle.testkit.runner.TaskOutcome
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File
import java.util.jar.JarFile

class SpringApplicationPluginTest {

    @TempDir
    lateinit var projectDir: File

    @Test
    fun `packages an application that uses a module`() {
        write(
            "settings.gradle.kts",
            """
            plugins { id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0" }
            dependencyResolutionManagement {
                repositories { mavenCentral() }
                versionCatalogs {
                    create("libs") { from(files("${System.getProperty("menulabs.catalog")}")) }
                }
            }
            include("application", "greeting")
            """,
        )
        write("greeting/build.gradle.kts", """plugins { id("menulabs.spring.module") }""")
        write(
            "greeting/src/main/kotlin/greeting/GreetingService.kt",
            """
            package greeting

            import org.springframework.stereotype.Service

            @Service
            class GreetingService {
                fun greet() = "hello"
            }
            """,
        )
        write(
            "application/build.gradle.kts",
            """
            plugins { id("menulabs.spring.application") }
            dependencies { implementation(project(":greeting")) }
            """,
        )
        write(
            "application/src/main/kotlin/application/SampleApplication.kt",
            """
            package application

            import org.springframework.boot.autoconfigure.SpringBootApplication
            import org.springframework.boot.runApplication

            @SpringBootApplication
            class SampleApplication

            fun main(args: Array<String>) {
                runApplication<SampleApplication>(*args)
            }
            """,
        )

        val result = GradleRunner.create()
            .withProjectDir(projectDir)
            .withPluginClasspath()
            .withArguments(":application:bootJar", "--configuration-cache")
            .build()

        assertEquals(TaskOutcome.SUCCESS, result.task(":application:bootJar")?.outcome)
        JarFile(projectDir.resolve("application/build/libs/application.jar")).use { jar ->
            assertEquals("application.SampleApplicationKt", jar.manifest.mainAttributes.getValue("Start-Class"))
            assertTrue(jar.getEntry("BOOT-INF/lib/greeting.jar") != null)
        }
    }

    private fun write(path: String, content: String) {
        val file = projectDir.resolve(path)
        file.parentFile.mkdirs()
        file.writeText(content.trimIndent())
    }
}
