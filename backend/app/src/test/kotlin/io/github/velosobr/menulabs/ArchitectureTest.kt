package io.github.velosobr.menulabs

import com.tngtech.archunit.core.importer.ClassFileImporter
import com.tngtech.archunit.core.importer.ImportOption
import com.tngtech.archunit.library.GeneralCodingRules.NO_CLASSES_SHOULD_ACCESS_STANDARD_STREAMS
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.io.File

private val tableInSql = Regex("""\b(?:FROM|JOIN|INTO|UPDATE|REFERENCES|TABLE)\s+([a-z_]+)\.[a-z_]+""")

class ArchitectureTest {

    private val productionClasses = ClassFileImporter()
        .withImportOption(ImportOption.DoNotIncludeTests())
        .importPackages("io.github.velosobr.menulabs")

    @Test
    fun `nothing bypasses the log mask by writing to the standard streams`() {
        NO_CLASSES_SHOULD_ACCESS_STANDARD_STREAMS.check(productionClasses)
    }

    @Test
    fun `a module only reads and writes the tables of its own schema`() {
        val tables = File("..").walk()
            .filter { it.extension in setOf("kt", "sql") && "/src/main/" in it.invariantSeparatorsPath }
            .flatMap { file ->
                val module = file.relativeTo(File("..")).invariantSeparatorsPath.substringBefore('/')
                tableInSql.findAll(file.readText()).map { Triple(module, it.groupValues[1], file.name) }
            }
            .toList()

        assertTrue(setOf("accounts", "admin", "catalog", "media", "orders", "stores").all { schema -> tables.any { it.second == schema } }) { "$tables" }
        assertEquals(emptyList<Any>(), tables.filter { (module, schema) -> module != schema })
    }
}
