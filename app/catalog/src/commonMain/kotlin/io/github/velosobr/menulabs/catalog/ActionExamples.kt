package io.github.velosobr.menulabs.catalog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import io.github.velosobr.menulabs.app.core.presentation.DesignTokens
import io.github.velosobr.menulabs.app.core.presentation.component.ActionButton
import io.github.velosobr.menulabs.app.core.presentation.component.ActionIconButton
import io.github.velosobr.menulabs.app.core.presentation.component.ActionStyle
import io.github.velosobr.menulabs.app.core.presentation.component.Tag
import io.github.velosobr.menulabs.app.core.presentation.component.TagStyle
import io.github.velosobr.menulabs.app.resources.Res
import io.github.velosobr.menulabs.app.resources.arrow_left
import io.github.velosobr.menulabs.app.resources.message_circle
import io.github.velosobr.menulabs.app.resources.plus

@Composable
internal fun ButtonExamples() = Examples {
    ActionButton("Aceitar pedido", {}, Modifier.fillMaxWidth())
    ActionButton("Aceitar pedido", {}, Modifier.fillMaxWidth(), style = ActionStyle.SECONDARY)
    ActionButton("Aceitar pedido", {}, Modifier.fillMaxWidth(), isLoading = true)
    ActionButton("Aceitar pedido", {}, Modifier.fillMaxWidth(), isEnabled = false)
    ActionButton("Continuar com 2 itens", {}, Modifier.fillMaxWidth(), value = "R$ 55,80")
    ActionButton("Recusar pedido", {}, Modifier.fillMaxWidth(), style = ActionStyle.DANGER)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(DesignTokens.space2)) {
        ActionButton("WhatsApp", {}, style = ActionStyle.OUTLINE, icon = Res.drawable.message_circle, isCompact = true)
        ActionButton("Novo pedido", {}, style = ActionStyle.SECONDARY, icon = Res.drawable.plus, isCompact = true)
        ActionButton("Mudar itens", {}, style = ActionStyle.TEXT)
        ActionButton("Recusar", {}, style = ActionStyle.DANGER_TEXT)
        ActionButton("Recusar", {}, style = ActionStyle.DANGER_TEXT, isEnabled = false)
    }
}

@Composable
internal fun IconButtonExamples() = Examples {
    Row(horizontalArrangement = Arrangement.spacedBy(DesignTokens.space2)) {
        ActionIconButton(Res.drawable.arrow_left, "Voltar", {})
        ActionIconButton(Res.drawable.plus, "Novo pedido", {}, isFilled = true)
        ActionIconButton(Res.drawable.plus, "Novo pedido", {}, isEnabled = false)
    }
}

@Composable
internal fun TagExamples() = Examples {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(DesignTokens.space2), verticalArrangement = Arrangement.spacedBy(DesignTokens.space2)) {
        Tag("Recebido", style = TagStyle.ATTENTION)
        Tag("Em preparo")
        Tag("Confirmado", style = TagStyle.POSITIVE)
        Tag("Saiu para entrega")
    }
}

@Preview
@Composable
private fun ButtonPreview() = CatalogTheme(isDark = false, fontScale = 1f) { ButtonExamples() }

@Preview
@Composable
private fun TagPreview() = CatalogTheme(isDark = true, fontScale = 1f) { TagExamples() }
