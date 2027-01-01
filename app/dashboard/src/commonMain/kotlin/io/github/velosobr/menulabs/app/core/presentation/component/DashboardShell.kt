package io.github.velosobr.menulabs.app.core.presentation.component

import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.velosobr.menulabs.app.core.presentation.DesignTokens
import io.github.velosobr.menulabs.app.core.presentation.component.support.LocalShell
import io.github.velosobr.menulabs.app.core.presentation.component.support.Shell
import io.github.velosobr.menulabs.app.core.presentation.component.support.focusRing
import io.github.velosobr.menulabs.app.core.presentation.forFontScale
import io.github.velosobr.menulabs.app.core.presentation.withFontScale
import io.github.velosobr.menulabs.app.core.presentation.wideWidth
import io.github.velosobr.menulabs.app.resources.Res
import io.github.velosobr.menulabs.app.resources.app_name
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

data class MenuItem(val text: String, val icon: DrawableResource)

/**
 * The bottom menu appears from two [items] on.
 *
 * @param storeName Null while it is unknown.
 * @param storeStatus Null while it is unknown.
 * @param isInsideDetail Hides the bottom menu, and leaves the room to the actions of the detail.
 */
@Composable
fun DashboardShell(
    items: List<MenuItem>,
    selected: Int,
    onSelect: (Int) -> Unit,
    storeName: String?,
    storeStatus: StoreStatus?,
    onStoreStatusClick: () -> Unit,
    modifier: Modifier = Modifier,
    isInsideDetail: Boolean = false,
    content: @Composable () -> Unit,
) {
    BoxWithConstraints(modifier.fillMaxSize()) {
        val hasSideMenu = maxWidth.forFontScale() >= wideWidth
        CompositionLocalProvider(LocalShell provides Shell(hasSideMenu, storeStatus, onStoreStatusClick)) {
            Row {
                if (hasSideMenu) SideMenu(items, selected, onSelect, storeName, storeStatus, onStoreStatusClick)
                Column(Modifier.weight(1f)) {
                    val hasBottomMenu = !hasSideMenu && !isInsideDetail && items.size > 1
                    val used = if (hasBottomMenu) WindowInsetsSides.Bottom else WindowInsetsSides.Start
                    val insets = if (hasBottomMenu || hasSideMenu) WindowInsets.safeDrawing.only(used) else WindowInsets(0)
                    Box(Modifier.weight(1f).consumeWindowInsets(insets)) { content() }
                    if (hasBottomMenu) BottomMenu(items, selected, onSelect)
                }
            }
        }
    }
}

@Composable
private fun BottomMenu(items: List<MenuItem>, selected: Int, onSelect: (Int) -> Unit) {
    Surface {
        Column(Modifier.windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal))) {
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Row(Modifier.selectableGroup()) {
                items.forEachIndexed { index, item -> BottomMenuItem(item, index == selected, { onSelect(index) }, Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
private fun BottomMenuItem(item: MenuItem, isSelected: Boolean, onSelect: () -> Unit, modifier: Modifier) {
    val interactions = remember { MutableInteractionSource() }
    val colors = MaterialTheme.colorScheme
    val style = MaterialTheme.typography.bodySmall
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
        modifier = modifier
            .focusRing(interactions, MaterialTheme.shapes.medium)
            .selectable(isSelected, interactions, ripple(), role = Role.Tab, onClick = onSelect)
            .heightIn(min = 64.dp)
            .padding(top = DesignTokens.space2, bottom = DesignTokens.space3),
    ) {
        Box(
            Modifier.size(width = 56.dp, height = 32.dp).clip(CircleShape).background(if (isSelected) colors.primaryContainer else colors.surface),
            contentAlignment = Alignment.Center,
        ) {
            Icon(painterResource(item.icon), contentDescription = null, Modifier.size(18.dp), tint = if (isSelected) colors.onPrimaryContainer else colors.onSurfaceVariant)
        }
        Text(
            item.text,
            color = if (isSelected) colors.onSurface else colors.onSurfaceVariant,
            autoSize = TextAutoSize.StepBased(minFontSize = 10.sp, maxFontSize = style.fontSize, stepSize = 0.5.sp),
            maxLines = 1,
            style = style,
        )
    }
}

@Composable
private fun SideMenu(
    items: List<MenuItem>,
    selected: Int,
    onSelect: (Int) -> Unit,
    storeName: String?,
    storeStatus: StoreStatus?,
    onStoreStatusClick: () -> Unit,
) {
    Surface(Modifier.fillMaxHeight()) {
        val sides = WindowInsetsSides.Vertical + WindowInsetsSides.Start
        BoxWithConstraints(Modifier.windowInsetsPadding(WindowInsets.safeDrawing.only(sides))) {
            Column(
                verticalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .width(232.dp.withFontScale())
                    .verticalScroll(rememberScrollState())
                    .heightIn(min = maxHeight)
                    .padding(horizontal = DesignTokens.space3, vertical = 20.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(DesignTokens.space5)) {
                    Brand(Modifier.padding(horizontal = DesignTokens.space2))
                    Column(Modifier.selectableGroup(), Arrangement.spacedBy(DesignTokens.space1)) {
                        items.forEachIndexed { index, item -> SideMenuItem(item, index == selected, onSelect = { onSelect(index) }) }
                    }
                }
                Column(
                    verticalArrangement = Arrangement.spacedBy(DesignTokens.space1),
                    modifier = Modifier.padding(start = DesignTokens.space2, top = DesignTokens.space5, end = DesignTokens.space2),
                ) {
                    storeName?.let { Text(it, fontWeight = DesignTokens.fontWeightBold) }
                    storeStatus?.let { StoreStatusButton(it, onStoreStatusClick) }
                }
            }
        }
    }
}

@Composable
private fun SideMenuItem(item: MenuItem, isSelected: Boolean, onSelect: () -> Unit) {
    val interactions = remember { MutableInteractionSource() }
    val colors = MaterialTheme.colorScheme
    val shape = MaterialTheme.shapes.medium
    val content = if (isSelected) colors.onPrimaryContainer else colors.onSurfaceVariant
    Row(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .focusRing(interactions, shape)
            .clip(shape)
            .background(if (isSelected) colors.primaryContainer else colors.surface)
            .selectable(isSelected, interactions, ripple(), role = Role.Tab, onClick = onSelect)
            .heightIn(min = DesignTokens.sizeTouch)
            .padding(horizontal = DesignTokens.space3),
    ) {
        Icon(painterResource(item.icon), contentDescription = null, Modifier.size(18.dp), tint = content)
        Text(item.text, color = content, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
fun Brand(modifier: Modifier = Modifier) {
    Row(modifier, Arrangement.spacedBy(DesignTokens.space2), Alignment.CenterVertically) {
        BrandSymbol()
        Text(stringResource(Res.string.app_name), style = MaterialTheme.typography.titleLarge)
    }
}
