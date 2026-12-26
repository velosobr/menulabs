package io.github.velosobr.menulabs.buildlogic

import org.gradle.testkit.runner.GradleRunner
import org.gradle.testkit.runner.TaskOutcome
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File

class KotlinMultiplatformPluginTest {

    @TempDir
    lateinit var projectDir: File

    @BeforeEach
    fun setUp() {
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
        write("build.gradle.kts", """plugins { id("menulabs.kotlin.multiplatform") }""")
        write("src/commonMain/kotlin/Greeting.kt", """public fun greeting(): String = "hello"""")
    }

    @Test
    fun `runs JUnit tests against classes that Java 17 can load`() {
        write(
            "src/jvmTest/kotlin/GreetingTest.kt",
            """
            import org.junit.jupiter.api.Assertions.assertEquals
            import org.junit.jupiter.api.Test

            class GreetingTest {
                @Test
                fun greets() = assertEquals("hello", greeting())
            }
            """,
        )

        val result = gradle("jvmTest").build()

        assertEquals(TaskOutcome.SUCCESS, result.task(":jvmTest")?.outcome)
        val classFile = projectDir.resolve("build/classes/kotlin/jvm/main/GreetingKt.class").readBytes()
        assertEquals(JAVA_17_CLASS_VERSION, classFile[MAJOR_VERSION_OFFSET].toInt())
    }

    @Test
    fun `rejects a Java API newer than 17`() {
        write("src/jvmMain/kotlin/Newer.kt", """public fun virtual(): Any = Thread.ofVirtual()""")

        val result = gradle("compileKotlinJvm").buildAndFail()

        assertTrue(result.output.contains("ofVirtual")) { result.output }
    }

    @Test
    fun `requires explicit visibility`() {
        write("src/commonMain/kotlin/Implicit.kt", """fun implicit(): Int = 1""")

        val result = gradle("compileKotlinJvm").buildAndFail()

        assertTrue(result.output.contains("Visibility must be specified")) { result.output }
    }

    @Test
    fun `builds for iOS devices and simulators`() {
        val result = gradle("assemble", "--dry-run").build()

        assertTrue(result.output.contains(":compileKotlinIosArm64 ")) { result.output }
        assertTrue(result.output.contains(":compileKotlinIosSimulatorArm64 ")) { result.output }
    }

    private fun gradle(vararg arguments: String): GradleRunner = GradleRunner.create()
        .withProjectDir(projectDir)
        .withPluginClasspath()
        .withArguments(*arguments, "--configuration-cache")

    private fun write(path: String, content: String) {
        val file = projectDir.resolve(path)
        file.parentFile.mkdirs()
        file.writeText(content.trimIndent())
    }

    private companion object {
        const val JAVA_17_CLASS_VERSION = 61
        const val MAJOR_VERSION_OFFSET = 7
    }
}
