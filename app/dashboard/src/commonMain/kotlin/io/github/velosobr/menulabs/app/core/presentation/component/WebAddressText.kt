package io.github.velosobr.menulabs.app.core.presentation.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.UriHandler
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import io.github.velosobr.menulabs.app.core.presentation.DesignTokens
import io.github.velosobr.menulabs.app.core.presentation.component.support.focusRing

/**
 * A sentence that opens a page in the browser.
 *
 * @param text Contains [address], which is shown in bold.
 */
@Composable
fun WebAddressText(text: String, address: String, url: String, modifier: Modifier = Modifier) {
    val interactions = remember { MutableInteractionSource() }
    val browser = LocalUriHandler.current
    val sentence = buildAnnotatedString {
        append(text.substringBefore(address))
        withStyle(SpanStyle(fontWeight = DesignTokens.fontWeightBold)) { append(address) }
        append(text.substringAfter(address))
    }
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxWidth()
            .focusRing(interactions, MaterialTheme.shapes.small)
            .clip(MaterialTheme.shapes.small)
            .clickable(interactions, ripple(), role = Role.Button) { browser.openIfPossible(url) }
            .heightIn(min = DesignTokens.sizeTouch),
    ) {
        Text(sentence, textAlign = TextAlign.Center)
    }
}

// Android throws the first one without a browser, and the desktop the second.
private fun UriHandler.openIfPossible(url: String) {
    try {
        openUri(url)
    } catch (_: IllegalArgumentException) {
    } catch (_: UnsupportedOperationException) {
    }
}
