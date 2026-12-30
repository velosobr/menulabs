package io.github.velosobr.menulabs.bff

import com.tngtech.archunit.core.importer.ClassFileImporter
import com.tngtech.archunit.core.importer.ImportOption
import com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses
import com.tngtech.archunit.library.GeneralCodingRules.NO_CLASSES_SHOULD_ACCESS_STANDARD_STREAMS
import com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices
import org.junit.jupiter.api.Test

class ArchitectureTest {

    private val productionClasses = ClassFileImporter()
        .withImportOption(ImportOption.DoNotIncludeTests())
        .importPackages("io.github.velosobr.menulabs.bff")

    @Test
    fun `nothing bypasses the log mask by writing to the standard streams`() {
        NO_CLASSES_SHOULD_ACCESS_STANDARD_STREAMS.check(productionClasses)
    }

    @Test
    fun `only the colors of the store are written without escaping`() {
        noClasses().that().haveNameNotMatching(""".*\.PageRenderer(\$.*)?""")
            .should().dependOnClassesThat().haveFullyQualifiedName("kotlinx.html.Unsafe")
            .check(productionClasses)
    }

    @Test
    fun `storefront and dashboard do not depend on each other`() {
        slices().matching("io.github.velosobr.menulabs.bff.(storefront|dashboard)..")
            .should().notDependOnEachOther()
            .allowEmptyShould(true)
            .check(productionClasses)
    }
}
