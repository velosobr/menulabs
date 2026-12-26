package io.github.velosobr.menulabs

import com.tngtech.archunit.core.importer.ClassFileImporter
import com.tngtech.archunit.core.importer.ImportOption
import com.tngtech.archunit.library.GeneralCodingRules.NO_CLASSES_SHOULD_ACCESS_STANDARD_STREAMS
import org.junit.jupiter.api.Test

class ArchitectureTest {

    private val productionClasses = ClassFileImporter()
        .withImportOption(ImportOption.DoNotIncludeTests())
        .importPackages("io.github.velosobr.menulabs")

    @Test
    fun `nothing bypasses the log mask by writing to the standard streams`() {
        NO_CLASSES_SHOULD_ACCESS_STANDARD_STREAMS.check(productionClasses)
    }
}
