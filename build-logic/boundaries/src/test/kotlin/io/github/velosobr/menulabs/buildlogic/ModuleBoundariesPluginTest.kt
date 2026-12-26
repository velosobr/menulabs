package io.github.velosobr.menulabs.buildlogic

import org.gradle.testkit.runner.BuildResult
import org.gradle.testkit.runner.GradleRunner
import org.gradle.testkit.runner.TaskOutcome
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource
import java.io.File

class ModuleBoundariesPluginTest {

    @TempDir
    lateinit var projectDir: File

    @ParameterizedTest
    @CsvSource(
        ":backend:order, :backend:common",
        ":backend:app, :backend:order",
        ":backend:app, :backend:common",
        ":backend:common, :shared",
        ":backend:order, :shared",
        ":backend:order, :api-contract",
        ":bff, :shared",
        ":bff, :api-contract",
        ":app:core, :app:design",
        ":app:core, :shared",
        ":app:core, :api-contract",
    )
    fun `allowed dependency passes`(from: String, to: String) {
        givenModules(from to to)

        val result = runner("$from:check").build()

        assertEquals(TaskOutcome.SUCCESS, result.task("$from:checkModuleBoundaries")?.outcome)
    }

    @ParameterizedTest
    @CsvSource(
        ":bff, :backend:catalog",
        ":backend:order, :backend:catalog",
        ":backend:order, :backend:app",
        ":backend:common, :backend:order",
        ":backend:common, :backend:app",
        ":backend:order, :bff",
        ":backend:order, :app:core",
        ":app:core, :backend:catalog",
        ":app:core, :bff",
        ":shared, :backend:catalog",
        ":shared, :bff",
        ":shared, :app:core",
        ":api-contract, :backend:catalog",
        ":api-contract, :bff",
    )
    fun `forbidden dependency fails`(from: String, to: String) {
        givenModules(from to to)

        val result = runner("$from:check").buildAndFail()

        assertEquals(TaskOutcome.FAILED, result.task("$from:checkModuleBoundaries")?.outcome)
        assertOutputContains(result, "$from must not depend on $to")
    }

    @Test
    fun `failure lists the allowed areas`() {
        givenModules(":bff" to ":backend:catalog")

        val result = runner("check").buildAndFail()

        assertOutputContains(result, "Allowed areas for bff: api-contract, bff, shared")
    }

    @Test
    fun `failure between backend modules lists the allowed modules`() {
        givenModules(":backend:order" to ":backend:catalog")

        val result = runner("check").buildAndFail()

        assertOutputContains(result, "Allowed backend modules: :backend:common")
    }

    @Test
    fun `default build runs the check`() {
        givenModules(":bff" to ":backend:catalog")

        val result = runner("build").buildAndFail()

        assertOutputContains(result, ":bff must not depend on :backend:catalog")
    }

    @Test
    fun `test dependencies are checked`() {
        givenModules(":bff" to ":backend:catalog", configuration = "testImplementation")

        val result = runner("check").buildAndFail()

        assertOutputContains(result, ":bff must not depend on :backend:catalog")
    }

    @Test
    fun `links that the Kotlin plugin creates between modules are ignored`() {
        val configuration = "swiftPMDependenciesForLockFilesMetadataClasspathDependencies"
        givenModules(":shared" to ":app:core", configuration)
        val buildFile = projectDir.resolve("shared/build.gradle.kts")
        buildFile.writeText(buildFile.readText().replace("dependencies {", "val $configuration by configurations.creating\ndependencies {"))

        val result = runner(":shared:check").build()

        assertEquals(TaskOutcome.SUCCESS, result.task(":shared:checkModuleBoundaries")?.outcome)
    }

    @Test
    fun `unknown area fails even without plugins or dependencies`() {
        writeSettings(":tools")
        projectDir.resolve("tools").mkdirs()

        val result = runner("check").buildAndFail()

        assertOutputContains(result, ":tools is outside the known areas")
    }

    @Test
    fun `configuration cache is reused`() {
        givenModules(":bff" to ":shared")

        runner("check").build()
        val second = runner("check").build()

        assertOutputContains(second, "Reusing configuration cache")
    }

    private fun givenModules(dependency: Pair<String, String>, configuration: String = "implementation") {
        val (from, to) = dependency
        writeSettings(from, to)
        writeBuildFile(from, "dependencies { $configuration(project(\"$to\")) }")
        writeBuildFile(to)
    }

    private fun writeSettings(vararg modules: String) {
        projectDir.resolve("settings.gradle.kts").writeText(
            """
            plugins { id("menulabs.module-boundaries") }
            include(${modules.joinToString { "\"$it\"" }})
            """.trimIndent(),
        )
    }

    private fun writeBuildFile(module: String, content: String = "") {
        val directory = projectDir.resolve(module.removePrefix(":").replace(':', '/'))
        directory.mkdirs()
        directory.resolve("build.gradle.kts").writeText("plugins { `java-library` }\n$content\n")
    }

    private fun runner(vararg arguments: String): GradleRunner =
        GradleRunner.create()
            .withProjectDir(projectDir)
            .withPluginClasspath()
            .withArguments(*arguments, "--configuration-cache")

    private fun assertOutputContains(result: BuildResult, expected: String) {
        assertTrue(result.output.contains(expected)) { "Expected \"$expected\" in:\n${result.output}" }
    }
}
