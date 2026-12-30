package io.github.velosobr.menulabs.catalog

import androidx.compose.runtime.Composable
import com.tngtech.archunit.core.domain.JavaModifier
import com.tngtech.archunit.core.importer.ClassFileImporter
import com.tngtech.archunit.core.importer.ImportOption
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

private const val COMPONENTS = "io.github.velosobr.menulabs.app.core.presentation.component"
private const val CATALOG = "io.github.velosobr.menulabs.catalog"

class CatalogCompletenessTest {

    @Test
    fun `the catalog shows every component`() {
        val components = ClassFileImporter().withImportOption(ImportOption.DoNotIncludeTests()).importPackages(COMPONENTS, CATALOG)
            .filter { it.packageName == COMPONENTS }
            .flatMap { it.methods }
            .filter { JavaModifier.PUBLIC in it.modifiers && it.isAnnotatedWith(Composable::class.java) && it.name != "focusRing" }

        val missing = components.filter { component -> component.accessesToSelf.none { it.originOwner.packageName == CATALOG } }

        assertTrue(components.isNotEmpty())
        assertEquals(emptyList<String>(), missing.map { it.name })
    }
}
