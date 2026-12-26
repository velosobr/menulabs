package io.github.velosobr.menulabs.app

import com.tngtech.archunit.base.DescribedPredicate.alwaysTrue
import com.tngtech.archunit.core.domain.JavaClass.Predicates.resideInAnyPackage
import com.tngtech.archunit.core.domain.JavaClasses
import com.tngtech.archunit.core.importer.ClassFileImporter
import com.tngtech.archunit.core.importer.ImportOption
import com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses
import com.tngtech.archunit.library.GeneralCodingRules.NO_CLASSES_SHOULD_ACCESS_STANDARD_STREAMS
import com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices
import org.junit.jupiter.api.Test

private const val APP = "io.github.velosobr.menulabs.app"

class ArchitectureTest {

    private val productionClasses: JavaClasses = ClassFileImporter()
        .withImportOption(ImportOption.DoNotIncludeTests())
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
    }
}
