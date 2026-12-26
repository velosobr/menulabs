package io.github.velosobr.menulabs.buildlogic

import org.gradle.testkit.runner.GradleRunner
import org.gradle.testkit.runner.TaskOutcome
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File

class KotlinJvmPluginTest {

    @TempDir
    lateinit var projectDir: File

    @Test
    fun `compiles Kotlin and runs JUnit tests on Java 25`() {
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
            """,
        )
        write("build.gradle.kts", """plugins { id("menulabs.kotlin.jvm") }""")
        write("src/main/kotlin/Greeting.kt", """fun javaVersion(): Int = Runtime.version().feature()""")
        write(
            "src/test/kotlin/GreetingTest.kt",
            """
            import org.junit.jupiter.api.Assertions.assertEquals
            import org.junit.jupiter.api.Test

            class GreetingTest {
                @Test
                fun runsOnJava25() = assertEquals(25, javaVersion())
            }
            """,
        )

        val result = GradleRunner.create()
            .withProjectDir(projectDir)
            .withPluginClasspath()
            .withArguments("test", "--configuration-cache")
            .build()

        assertEquals(TaskOutcome.SUCCESS, result.task(":test")?.outcome)
        assertEquals(1, projectDir.resolve("build/test-results/test").listFiles { file -> file.extension == "xml" }?.size)
    }

    private fun write(path: String, content: String) {
        val file = projectDir.resolve(path)
        file.parentFile.mkdirs()
        file.writeText(content.trimIndent())
    }
}
