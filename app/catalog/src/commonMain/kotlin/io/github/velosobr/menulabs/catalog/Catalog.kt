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

@Composable
fun Catalog() {
    val systemFontScale = LocalDensity.current.fontScale
    val isSystemDark = isSystemInDarkTheme()
    var chosenTheme by rememberSaveable { mutableStateOf<Boolean?>(null) }
    var isFontLarge by rememberSaveable { mutableStateOf(false) }
    val isDark = chosenTheme ?: isSystemDark

    CatalogTheme(isDark, if (isFontLarge) LARGE_FONT else systemFontScale) {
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
            items(catalogSections, key = { it.title }) { section ->
                Column {
                    Text(
                        section.title,
                        Modifier.semantics { heading() }.padding(start = DesignTokens.space4, top = DesignTokens.space3),
                        style = MaterialTheme.typography.titleLarge,
                    )
                    section.content()
                }
            }
        }
    }
}
