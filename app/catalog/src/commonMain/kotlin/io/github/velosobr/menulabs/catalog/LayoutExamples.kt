package io.github.velosobr.menulabs.catalog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import io.github.velosobr.menulabs.app.core.presentation.DesignTokens
import io.github.velosobr.menulabs.app.core.presentation.component.ActionBar
import io.github.velosobr.menulabs.app.core.presentation.component.ActionButton
import io.github.velosobr.menulabs.app.core.presentation.component.ActionIconButton
import io.github.velosobr.menulabs.app.core.presentation.component.ActionStyle
import io.github.velosobr.menulabs.app.core.presentation.component.Brand
import io.github.velosobr.menulabs.app.core.presentation.component.BrandSymbol
import io.github.velosobr.menulabs.app.core.presentation.component.DashboardShell
import io.github.velosobr.menulabs.app.core.presentation.component.ListDetail
import io.github.velosobr.menulabs.app.core.presentation.component.ListRow
import io.github.velosobr.menulabs.app.core.presentation.component.MenuItem
import io.github.velosobr.menulabs.app.core.presentation.component.Section
import io.github.velosobr.menulabs.app.core.presentation.component.StoreStatus
import io.github.velosobr.menulabs.app.core.presentation.component.StoreStatusButton
import io.github.velosobr.menulabs.app.core.presentation.component.Tag
import io.github.velosobr.menulabs.app.core.presentation.component.TagStyle
import io.github.velosobr.menulabs.app.core.presentation.component.TopBar
import io.github.velosobr.menulabs.app.core.presentation.component.TwoColumns
import io.github.velosobr.menulabs.app.resources.Res
import io.github.velosobr.menulabs.app.resources.ban
import io.github.velosobr.menulabs.app.resources.history
import io.github.velosobr.menulabs.app.resources.plus
import io.github.velosobr.menulabs.app.resources.receipt_text

@Composable
internal fun BrandExamples() = Examples {
    Brand()
    BrandSymbol()
    StoreStatus.entries.forEach { StoreStatusButton(it, {}) }
}

private val menu = listOf(
    MenuItem("Pedidos", Res.drawable.receipt_text),
    MenuItem("Esgotados", Res.drawable.ban),
    MenuItem("Histórico", Res.drawable.history),
)
private val customers = listOf("148" to "Marina Souza", "147" to "Rafael Torres", "146" to "Dona Cida")

/** The layouts together, with sample content. It is not a screen of the app. */
@Composable
internal fun LayoutExample(onClose: () -> Unit) {
    var tab by rememberSaveable { mutableIntStateOf(0) }
    var openOrder by rememberSaveable { mutableStateOf<String?>(null) }
    DashboardShell(menu, tab, { tab = it }, "Brasa 27", StoreStatus.OPEN, onStoreStatusClick = {}, isInsideDetail = openOrder != null) {
        ListDetail(
            isDetailOpen = openOrder != null,
            topBar = { TopBar(menu[tab].text) { ActionIconButton(Res.drawable.plus, "Fechar o exemplo", onClose, isFilled = true) } },
            list = { hasDetailBeside -> OrderListExample(openOrder, hasDetailBeside, onOpen = { openOrder = it }) },
            detail = { isAlone -> openOrder?.let { DetailExample(it, isAlone, onBack = { openOrder = null }) } },
        )
    }
}

@Composable
private fun OrderListExample(openOrder: String?, hasDetailBeside: Boolean, onOpen: (String) -> Unit) {
    val margin = if (hasDetailBeside) DesignTokens.space1 else DesignTokens.space4
    Column(
        Modifier.verticalScroll(rememberScrollState()).selectableGroup().padding(horizontal = margin, vertical = DesignTokens.space2),
        Arrangement.spacedBy(DesignTokens.space2),
    ) {
        customers.forEach { (number, customer) ->
            ListRow(number, customer, "Retirada", isSelected = number == openOrder, onClick = { onOpen(number) }) {
                Tag("Recebido", style = TagStyle.ATTENTION)
            }
        }
    }
}

@Composable
private fun DetailExample(number: String, isAlone: Boolean, onBack: () -> Unit) {
    Column {
        if (isAlone) TopBar("Pedido $number", onBackClick = onBack)
        TwoColumns(
            modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(DesignTokens.space4),
            first = {
                if (!isAlone) Text(number, style = MaterialTheme.typography.headlineLarge)
                Section(customers.first { it.first == number }.second) { Text("Retirada na loja") }
            },
            second = {
                Section("Itens") { Text("2 Brasa clássico") }
                Section("Dinheiro", trailing = { Tag("A receber", style = TagStyle.ATTENTION) })
            },
        )
        ActionBar(Modifier.fillMaxWidth(), secondary = { ActionButton("Recusar", onBack, style = ActionStyle.DANGER_TEXT) }) {
            ActionButton("Aceitar pedido", {}, it)
        }
    }
}

@Preview
@Composable
private fun PhonePreview() = CatalogTheme(isDark = false, fontScale = 1f) { LayoutExample {} }

@Preview(widthDp = 1280, heightDp = 800)
@Composable
private fun ComputerPreview() = CatalogTheme(isDark = true, fontScale = 1f) { LayoutExample {} }
