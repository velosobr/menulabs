package io.github.velosobr.menulabs.app.core.presentation.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.velosobr.menulabs.app.core.presentation.DesignTokens
import io.github.velosobr.menulabs.app.core.presentation.forFontScale
import io.github.velosobr.menulabs.app.core.presentation.isFontLarge
import io.github.velosobr.menulabs.app.core.presentation.wideWidth
import io.github.velosobr.menulabs.app.core.presentation.withFontScale

private val minimumPaneWidth = 360.dp
private val maximumListWidth = 440.dp
private val paneGap = 20.dp

private enum class Pane { LIST }

/**
 * The caller keeps which item is open, so it stays open when the window changes. The list comes back from the detail where it was.
 *
 * @param topBar Above the list. A detail that is alone has its own.
 * @param isBesideAlwaysFull The place beside the list has something to show also while no item is open.
 */
@Composable
fun ListDetail(
    isDetailOpen: Boolean,
    topBar: @Composable () -> Unit,
    list: @Composable (hasDetailBeside: Boolean) -> Unit,
    detail: @Composable (isAlone: Boolean) -> Unit,
    modifier: Modifier = Modifier,
    isBesideAlwaysFull: Boolean = false,
) {
    val listHolder = rememberSaveableStateHolder()
    BoxWithConstraints(modifier.fillMaxSize()) {
        val room = maxWidth - DesignTokens.space5 * 2 - paneGap
        val minimumWidth = minimumPaneWidth.withFontScale()
        if (room < minimumWidth * 2) {
            if (isDetailOpen) {
                detail(true)
            } else {
                Column {
                    topBar()
                    listHolder.SaveableStateProvider(Pane.LIST) { list(false) }
                }
            }
            return@BoxWithConstraints
        }
        Column {
            topBar()
            Row(
                horizontalArrangement = Arrangement.spacedBy(paneGap),
                modifier = Modifier
                    .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom + WindowInsetsSides.End))
                    .padding(start = DesignTokens.space5, end = DesignTokens.space5, bottom = DesignTokens.space5),
            ) {
                val listWidth = (room - minimumWidth).coerceIn(minimumWidth, maximumListWidth.withFontScale())
                Box(Modifier.width(listWidth).fillMaxHeight()) { listHolder.SaveableStateProvider(Pane.LIST) { list(true) } }
                Surface(shape = MaterialTheme.shapes.large, shadowElevation = 1.dp, modifier = Modifier.weight(1f).fillMaxHeight()) {
                    if (isDetailOpen || isBesideAlwaysFull) detail(false)
                }
            }
        }
    }
}

@Composable
fun TwoColumns(first: @Composable () -> Unit, second: @Composable () -> Unit, modifier: Modifier = Modifier) {
    BoxWithConstraints(modifier) {
        val gap = Arrangement.spacedBy(14.dp)
        if (maxWidth.forFontScale() >= wideWidth) {
            Row(horizontalArrangement = gap) {
                Column(Modifier.weight(1f), gap) { first() }
                Column(Modifier.weight(1f), gap) { second() }
            }
        } else {
            Column(verticalArrangement = gap) {
                first()
                second()
            }
        }
    }
}

/**
 * @param primary Receives the width that the button should have.
 */
@Composable
fun ActionBar(modifier: Modifier = Modifier, secondary: (@Composable () -> Unit)? = null, primary: @Composable (Modifier) -> Unit) {
    Surface(modifier.fillMaxWidth()) {
        Column(Modifier.windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal))) {
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            BoxWithConstraints(Modifier.padding(start = DesignTokens.space4, top = DesignTokens.space3, end = DesignTokens.space4, bottom = DesignTokens.space4)) {
                val isWide = maxWidth.forFontScale() >= wideWidth
                if (isFontLarge() && !isWide) {
                    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                        primary(Modifier.fillMaxWidth())
                        secondary?.invoke()
                    }
                } else {
                    Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(DesignTokens.space2, Alignment.End), Alignment.CenterVertically) {
                        primary(if (isWide) Modifier.widthIn(min = 360.dp) else Modifier.weight(1f))
                        secondary?.invoke()
                    }
                }
            }
        }
    }
}
