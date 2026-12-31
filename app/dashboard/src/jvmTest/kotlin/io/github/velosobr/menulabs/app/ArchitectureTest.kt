package io.github.velosobr.menulabs.app

import com.tngtech.archunit.base.DescribedPredicate.alwaysTrue
import com.tngtech.archunit.core.domain.JavaClass.Predicates.resideInAnyPackage
import com.tngtech.archunit.core.domain.JavaClasses
import com.tngtech.archunit.core.importer.ClassFileImporter
import com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses
import com.tngtech.archunit.library.GeneralCodingRules.NO_CLASSES_SHOULD_ACCESS_STANDARD_STREAMS
import com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices
import java.io.File
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

private const val APP = "io.github.velosobr.menulabs.app"

private val androidLog = Regex("""android\.util\.Log|Timber""")
private val deviceStorage = Regex("""SharedPreferences|DataStore\b|java\.util\.prefs|openFileOutput|java\.io\.File\b|java\.nio\.file""")
private val protectedStorage = setOf("KeystoreSecretStore.kt", "DpapiSecretStore.kt", "DesktopSecretStore.kt", "AppFolder.kt")

class ArchitectureTest {

    private val productionClasses: JavaClasses = ClassFileImporter()
        .withImportOption { location -> !location.contains("/jvm/test/") }
        .importPackages(APP)

    @Test
    fun `the domain knows no other layer and no framework`() {
        noClasses().that().resideInAPackage("..domain..")
            .should().dependOnClassesThat().resideInAnyPackage(
                "$APP..data..", "$APP..presentation..", "androidx.compose.ui..", "androidx.lifecycle..",
                "io.ktor..", "org.koin..", "kotlinx.serialization..",
            )
            .check(productionClasses)
    }

    @Test
    fun `the presentation does not know the data layer`() {
        noClasses().that().resideInAPackage("..presentation..")
            .should().dependOnClassesThat().resideInAnyPackage("$APP..data..", "io.ktor..")
            .check(productionClasses)
    }

    @Test
    fun `the core and each feature are independent`() {
        slices().matching("$APP.(*)..").should().notDependOnEachOther()
            .ignoreDependency(
                alwaysTrue(),
                resideInAnyPackage("$APP.core..", "$APP.resources.."),
            )
            .check(productionClasses)
    }

    @Test
    fun `nothing writes to the log`() {
        NO_CLASSES_SHOULD_ACCESS_STANDARD_STREAMS.check(productionClasses)
        assertEquals(emptyList<String>(), filesWith(androidLog))
    }

    @Test
    fun `only the protected storage writes to the device`() {
        assertEquals(emptyList<String>(), filesWith(deviceStorage).filterNot { it in protectedStorage })
    }

    private fun filesWith(use: Regex): List<String> {
        val folders = File("src").listFiles { folder -> folder.name.endsWith("Main") }.orEmpty().toList() + File("../android/src/main")
        val files = folders.flatMap { folder -> folder.walk().filter { it.extension == "kt" } }
        assertTrue(files.any { it.name == "KeystoreSecretStore.kt" } && files.any { it.name == "MainActivity.kt" })
        return files.filter { use.containsMatchIn(it.readText()) }.map { it.name }
    }
}
