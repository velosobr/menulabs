package io.github.velosobr.menulabs.catalog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import io.github.velosobr.menulabs.app.core.presentation.DesignTokens
import io.github.velosobr.menulabs.app.core.presentation.component.CheckOption
import io.github.velosobr.menulabs.app.core.presentation.component.FilterRow
import io.github.velosobr.menulabs.app.core.presentation.component.InputField
import io.github.velosobr.menulabs.app.core.presentation.component.PasswordField
import io.github.velosobr.menulabs.app.core.presentation.component.QuantityStepper
import io.github.velosobr.menulabs.app.core.presentation.component.RadioOption
import io.github.velosobr.menulabs.app.core.presentation.component.SearchField
import io.github.velosobr.menulabs.app.core.presentation.component.Segment
import io.github.velosobr.menulabs.app.core.presentation.component.SegmentedRow
import io.github.velosobr.menulabs.app.core.presentation.component.SwitchRow
import io.github.velosobr.menulabs.app.core.presentation.component.WebAddressText
import io.github.velosobr.menulabs.app.resources.Res
import io.github.velosobr.menulabs.app.resources.bike
import io.github.velosobr.menulabs.app.resources.store

@Composable
internal fun FieldExamples() = Examples {
    var name by remember { mutableStateOf("Paulo Lima") }
    var email by remember { mutableStateOf("beatriz@") }
    var password by remember { mutableStateOf("12345678") }
    var reason by remember { mutableStateOf("Acabou o gás da cozinha") }
    var search by remember { mutableStateOf("") }
    SearchField(search, { search = it }, "Buscar produto")
    InputField(name, { name = it }, "Nome")
    InputField(email, { email = it }, "E-mail", error = "Use um e-mail como nome@exemplo.com.")
    PasswordField(password, { password = it }, "Senha", help = "Pelo menos 8 caracteres.")
    InputField(reason, { reason = it }, "Conte o motivo", help = "Só a sua loja vê este texto.", minLines = 2, maxLength = 200)
    InputField("Centro", {}, "Bairro", isEnabled = false)
    WebAddressText("Crie pelo navegador, em menulabs.example.", "menulabs.example", "https://menulabs.example")
}

@Composable
internal fun FilterExamples() = Examples {
    var filter by remember { mutableIntStateOf(0) }
    var fulfillment by remember { mutableIntStateOf(0) }
    FilterRow(listOf("Todos 5", "Novos 2", "Em andamento 2", "Prontos 1"), filter, { filter = it })
    SegmentedRow(listOf(Segment("Entrega", Res.drawable.bike), Segment("Retirada", Res.drawable.store)), fulfillment, { fulfillment = it })
}

@Composable
internal fun OptionExamples() = Examples {
    var reason by remember { mutableIntStateOf(0) }
    var hasCheese by remember { mutableStateOf(true) }
    Column(Modifier.selectableGroup(), Arrangement.spacedBy(DesignTokens.space2)) {
        listOf("Item indisponível", "Loja sem condições de atender agora", "Outro motivo").forEachIndexed { index, text ->
            RadioOption(text, index == reason, { reason = index })
        }
    }
    CheckOption("Queijo cheddar", hasCheese, { hasCheese = it }, detail = "+ R$ 4,00")
    CheckOption("Bacon extra", false, {}, detail = "+ R$ 5,00", isEnabled = false)
}

@Composable
internal fun SwitchExamples() = Examples {
    var hasFries by remember { mutableStateOf(true) }
    var hasEgg by remember { mutableStateOf(false) }
    var quantity by remember { mutableIntStateOf(1) }
    SwitchRow("Fritas da casa", if (hasFries) "Disponível" else "Esgotado", hasFries, { hasFries = it })
    SwitchRow("Ovo", if (hasEgg) "Em Adicionais, usado em 2 produtos" else "Esgotado em 2 produtos", hasEgg, { hasEgg = it })
    SwitchRow("Queijo cheddar", "Em Adicionais, usado em 3 produtos", true, {}, isEnabled = false)
    QuantityStepper(quantity, { quantity = it }, "Duplo bacon", range = 0..9)
}

@Preview
@Composable
private fun FieldPreview() = CatalogTheme(isDark = false, fontScale = 1f) { FieldExamples() }

@Preview
@Composable
private fun OptionPreview() = CatalogTheme(isDark = true, fontScale = 1f) { OptionExamples() }
