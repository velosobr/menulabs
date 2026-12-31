package io.github.velosobr.menulabs.app.core.presentation.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.contentType
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.dp
import io.github.velosobr.menulabs.app.core.presentation.DesignTokens
import io.github.velosobr.menulabs.app.resources.Res
import io.github.velosobr.menulabs.app.resources.circle_alert
import io.github.velosobr.menulabs.app.resources.eye
import io.github.velosobr.menulabs.app.resources.eye_off
import io.github.velosobr.menulabs.app.resources.password_hide
import io.github.velosobr.menulabs.app.resources.password_show
import io.github.velosobr.menulabs.app.resources.search
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

private const val DISABLED_ALPHA = 0.38f

/** @param maxLength Also shows how much was written. */
@Composable
fun InputField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    help: String? = null,
    error: String? = null,
    isEnabled: Boolean = true,
    minLines: Int = 1,
    maxLength: Int? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    contentType: ContentType? = null,
) {
    Column(modifier, Arrangement.spacedBy(DesignTokens.space1)) {
        InputControl(
            value = value,
            onValueChange = { if (maxLength == null || it.length <= maxLength) onValueChange(it) },
            label = label,
            error = error,
            isEnabled = isEnabled,
            minLines = minLines,
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            contentType = contentType,
        )
        FieldNote(help, error, count = maxLength?.let { "${value.length}/$it" })
    }
}

@Composable
fun PasswordField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    help: String? = null,
    error: String? = null,
    imeAction: ImeAction = ImeAction.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
) {
    var isVisible by rememberSaveable { mutableStateOf(false) }
    Column(modifier, Arrangement.spacedBy(DesignTokens.space1)) {
        InputControl(
            value = value,
            onValueChange = onValueChange,
            label = label,
            error = error,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, autoCorrectEnabled = false, imeAction = imeAction),
            keyboardActions = keyboardActions,
            contentType = ContentType.Password,
            visualTransformation = if (isVisible) VisualTransformation.None else PasswordVisualTransformation(),
            trailing = {
                ActionIconButton(
                    icon = if (isVisible) Res.drawable.eye_off else Res.drawable.eye,
                    description = stringResource(if (isVisible) Res.string.password_hide else Res.string.password_show),
                    onClick = { isVisible = !isVisible },
                )
            },
        )
        FieldNote(help, error)
    }
}

@Composable
fun SearchField(value: String, onValueChange: (String) -> Unit, placeholder: String, modifier: Modifier = Modifier) {
    InputControl(
        value = value,
        onValueChange = onValueChange,
        placeholder = placeholder,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        leading = { Icon(painterResource(Res.drawable.search), contentDescription = null, Modifier.size(20.dp)) },
        modifier = modifier.semantics { contentDescription = placeholder },
    )
}

@Composable
private fun InputControl(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    placeholder: String? = null,
    error: String? = null,
    isEnabled: Boolean = true,
    minLines: Int = 1,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    contentType: ContentType? = null,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    val interactions = remember { MutableInteractionSource() }
    val isFocused by interactions.collectIsFocusedAsState()
    val colors = MaterialTheme.colorScheme
    val contentColor = if (isEnabled) colors.onSurface else colors.onSurface.copy(alpha = DISABLED_ALPHA)
    val (borderWidth, borderColor) = when {
        error != null -> 2.dp to colors.error
        isFocused -> 2.dp to colors.primary
        else -> 1.dp to if (isEnabled) colors.outline else colors.outlineVariant
    }
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        enabled = isEnabled,
        singleLine = minLines == 1,
        minLines = minLines,
        textStyle = MaterialTheme.typography.bodyLarge.copy(color = contentColor, lineHeightStyle = LineHeightStyle.Default),
        cursorBrush = SolidColor(colors.primary),
        interactionSource = interactions,
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        visualTransformation = visualTransformation,
        modifier = modifier.fillMaxWidth().semantics(mergeDescendants = true) {
            error?.let { error(it) }
            contentType?.let { this.contentType = it }
        },
        decorationBox = { input ->
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                label?.let { Text(it, color = contentColor, style = MaterialTheme.typography.labelLarge) }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(DesignTokens.space2),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(colors.surface, MaterialTheme.shapes.medium)
                        .border(borderWidth, borderColor, MaterialTheme.shapes.medium)
                        .heightIn(min = DesignTokens.sizeControl)
                        .padding(start = DesignTokens.space3, end = if (trailing == null) DesignTokens.space3 else 2.dp),
                ) {
                    leading?.invoke()
                    Box(Modifier.weight(1f).padding(vertical = DesignTokens.space3)) {
                        if (value.isEmpty() && placeholder != null) Text(placeholder, color = colors.onSurfaceVariant)
                        input()
                    }
                    trailing?.invoke()
                }
            }
        },
    )
}

@Composable
private fun FieldNote(help: String?, error: String?, count: String? = null) {
    val text = error ?: help
    if (text == null && count == null) return
    val color = if (error == null) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.error
    Row(horizontalArrangement = Arrangement.spacedBy(DesignTokens.space1)) {
        if (error != null) {
            Icon(painterResource(Res.drawable.circle_alert), contentDescription = null, Modifier.size(18.dp), tint = color)
        }
        Text(text.orEmpty(), Modifier.weight(1f), color = color, style = MaterialTheme.typography.bodySmall)
        count?.let { Text(it, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall) }
    }
}
