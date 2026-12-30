package io.github.velosobr.menulabs.app.core.presentation.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import io.github.velosobr.menulabs.app.core.presentation.DesignTokens
import io.github.velosobr.menulabs.app.core.presentation.isWindowWide
import io.github.velosobr.menulabs.app.resources.Res
import io.github.velosobr.menulabs.app.resources.close
import org.jetbrains.compose.resources.stringResource

private const val SCRIM_ALPHA = 0.4f

/** Asks before something that has consequences. */
@Composable
fun ConfirmDialog(
    title: String,
    text: String,
    confirmText: String,
    dismissText: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    confirmStyle: ActionStyle = ActionStyle.PRIMARY,
) {
    CenteredDialog(onDismiss, maxWidth = 400.dp) {
        DialogTitle(title, text)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(DesignTokens.space2, Alignment.End), modifier = Modifier.fillMaxWidth()) {
            ActionButton(dismissText, onDismiss, style = ActionStyle.TEXT)
            ActionButton(confirmText, onConfirm, style = confirmStyle)
        }
    }
}

/** Asks for a choice before going on. It comes from the bottom of a phone, and opens in the middle of a wide window. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChoiceSheet(title: String, text: String, onDismiss: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    if (isWindowWide()) {
        CenteredDialog(onDismiss, maxWidth = 480.dp) {
            DialogTitle(title, text)
            content()
        }
        return
    }
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        shape = RoundedCornerShape(topStart = DesignTokens.radiusSheet, topEnd = DesignTokens.radiusSheet),
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        contentColor = MaterialTheme.colorScheme.onSurface,
        scrimColor = MaterialTheme.colorScheme.scrim.copy(alpha = SCRIM_ALPHA),
        dragHandle = { SheetHandle() },
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(DesignTokens.space3),
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(start = DesignTokens.space4, end = DesignTokens.space4, bottom = DesignTokens.space5),
        ) {
            DialogTitle(title, text)
            content()
        }
    }
}

@Composable
private fun SheetHandle() {
    val description = stringResource(Res.string.close)
    Box(Modifier.size(DesignTokens.sizeTouch).semantics { contentDescription = description }, contentAlignment = Alignment.Center) {
        Box(Modifier.size(width = 32.dp, height = 4.dp).background(MaterialTheme.colorScheme.outline, CircleShape))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CenteredDialog(onDismiss: () -> Unit, maxWidth: Dp, content: @Composable ColumnScope.() -> Unit) {
    BasicAlertDialog(onDismiss, Modifier.padding(DesignTokens.space5).widthIn(max = maxWidth), DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(
            shape = RoundedCornerShape(DesignTokens.radiusSheet),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            contentColor = MaterialTheme.colorScheme.onSurface,
            shadowElevation = 8.dp,
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(DesignTokens.space3),
                modifier = Modifier.verticalScroll(rememberScrollState()).padding(DesignTokens.space5),
                content = content,
            )
        }
    }
}

@Composable
private fun DialogTitle(title: String, text: String) {
    Text(title, Modifier.semantics { heading() }, style = MaterialTheme.typography.titleLarge)
    Text(text, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyLarge)
}
