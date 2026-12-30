package io.github.velosobr.menulabs.catalog

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridItemSpan
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import io.github.velosobr.menulabs.app.core.presentation.DesignTokens
import io.github.velosobr.menulabs.app.core.presentation.component.ActionButton
import io.github.velosobr.menulabs.app.core.presentation.component.ActionStyle

private const val LARGE_FONT = 2f

/** @param section Title of the only section to show, already open. Null shows all of them. */
@Composable
fun Catalog(section: String? = null) {
    val systemFontScale = LocalDensity.current.fontScale
    val isSystemDark = isSystemInDarkTheme()
    var chosenTheme by rememberSaveable { mutableStateOf<Boolean?>(null) }
    var isFontLarge by rememberSaveable { mutableStateOf(false) }
    val isDark = chosenTheme ?: isSystemDark
    var openPage by rememberSaveable { mutableStateOf(catalogSections.find { it.title == section && it.page != null }?.title) }

    CatalogTheme(isDark, if (isFontLarge) LARGE_FONT else systemFontScale) {
        catalogSections.find { it.title == openPage }?.page?.let { page ->
            page { openPage = null }
            return@CatalogTheme
        }
        LazyVerticalStaggeredGrid(StaggeredGridCells.Adaptive(400.dp), Modifier.fillMaxSize().safeDrawingPadding()) {
            item(span = StaggeredGridItemSpan.FullLine) {
                Examples {
                    Text("Catálogo", Modifier.semantics { heading() }, style = MaterialTheme.typography.headlineLarge)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(DesignTokens.space2)) {
                        ActionButton(if (isDark) "Tema claro" else "Tema escuro", { chosenTheme = !isDark }, style = ActionStyle.OUTLINE, isCompact = true)
                        ActionButton(if (isFontLarge) "Fonte normal" else "Fonte ampliada", { isFontLarge = !isFontLarge }, style = ActionStyle.OUTLINE, isCompact = true)
                    }
                }
            }
            items(catalogSections.filter { section == null || it.title == section }, key = { it.title }) { shown ->
                Column {
                    Text(
                        shown.title,
                        Modifier.semantics { heading() }.padding(start = DesignTokens.space4, top = DesignTokens.space3),
                        style = MaterialTheme.typography.titleLarge,
                    )
                    shown.content()
                    shown.popup?.let { PopupExample(it, startsOpen = section != null) }
                    if (shown.page != null) Examples { ActionButton("Abrir em tela cheia", { openPage = shown.title }, style = ActionStyle.SECONDARY) }
                }
            }
        }
    }
}

@Composable
private fun PopupExample(popup: @Composable (onClose: () -> Unit) -> Unit, startsOpen: Boolean) = Examples {
    var isOpen by rememberSaveable { mutableStateOf(startsOpen) }
    ActionButton("Abrir", { isOpen = true }, style = ActionStyle.SECONDARY)
    if (isOpen) popup { isOpen = false }
}
