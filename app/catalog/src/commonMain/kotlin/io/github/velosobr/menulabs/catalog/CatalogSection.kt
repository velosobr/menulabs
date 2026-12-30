package io.github.velosobr.menulabs.catalog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import io.github.velosobr.menulabs.app.core.presentation.DashboardTheme
import io.github.velosobr.menulabs.app.core.presentation.DesignTokens

/**
 * @param popup Opens over the page, instead of being part of it.
 * @param page Takes the whole window.
 */
class CatalogSection(
    val title: String,
    val popup: (@Composable (onClose: () -> Unit) -> Unit)? = null,
    val page: (@Composable (onClose: () -> Unit) -> Unit)? = null,
    val content: @Composable () -> Unit = {},
)

val catalogSections = listOf(
    CatalogSection("Botões") { ButtonExamples() },
    CatalogSection("Botões de ícone") { IconButtonExamples() },
    CatalogSection("Etiquetas") { TagExamples() },
    CatalogSection("Campos") { FieldExamples() },
    CatalogSection("Filtros e alternador") { FilterExamples() },
    CatalogSection("Opções") { OptionExamples() },
    CatalogSection("Chaves e quantidade") { SwitchExamples() },
    CatalogSection("Avisos") { NoticeExamples() },
    CatalogSection("Avisos rápidos") { QuickNoticeExamples() },
    CatalogSection("Diálogo", popup = { DialogExample(it) }),
    CatalogSection("Folha de escolha", popup = { SheetExample(it) }),
    CatalogSection("Cartões, seções e linhas") { CardExamples() },
    CatalogSection("Tela vazia, erro e carregando") { SituationExamples() },
    CatalogSection("Marca e situação da loja") { BrandExamples() },
    CatalogSection("Menu, painéis e barra de ação", page = { LayoutExample(it) }),
)

@Composable
fun CatalogTheme(isDark: Boolean, fontScale: Float, content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, fontScale)) {
        DashboardTheme(isDark) { Surface(color = MaterialTheme.colorScheme.background, content = content) }
    }
}

@Composable
internal fun Examples(content: @Composable () -> Unit) {
    Column(Modifier.padding(DesignTokens.space4), Arrangement.spacedBy(DesignTokens.space3)) { content() }
}
