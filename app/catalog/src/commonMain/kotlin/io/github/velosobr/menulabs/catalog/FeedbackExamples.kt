package io.github.velosobr.menulabs.catalog

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import io.github.velosobr.menulabs.app.core.presentation.component.ActionButton
import io.github.velosobr.menulabs.app.core.presentation.component.ActionStyle
import io.github.velosobr.menulabs.app.core.presentation.component.ChoiceSheet
import io.github.velosobr.menulabs.app.core.presentation.component.ConfirmDialog
import io.github.velosobr.menulabs.app.core.presentation.component.ContentCard
import io.github.velosobr.menulabs.app.core.presentation.component.ListRow
import io.github.velosobr.menulabs.app.core.presentation.component.LoadingCards
import io.github.velosobr.menulabs.app.core.presentation.component.Notice
import io.github.velosobr.menulabs.app.core.presentation.component.NoticeStyle
import io.github.velosobr.menulabs.app.core.presentation.component.QuickNotice
import io.github.velosobr.menulabs.app.core.presentation.component.QuickNoticeHost
import io.github.velosobr.menulabs.app.core.presentation.component.RadioOption
import io.github.velosobr.menulabs.app.core.presentation.component.Section
import io.github.velosobr.menulabs.app.core.presentation.component.Situation
import io.github.velosobr.menulabs.app.core.presentation.component.Tag
import io.github.velosobr.menulabs.app.core.presentation.component.TagStyle
import io.github.velosobr.menulabs.app.resources.Res
import io.github.velosobr.menulabs.app.resources.cloud_off
import io.github.velosobr.menulabs.app.resources.receipt_text

@Composable
internal fun NoticeExamples() = Examples {
    Notice("Sem conexão desde 19h52", "Pedidos novos não vão aparecer. Estamos tentando reconectar.", NoticeStyle.ERROR)
    Notice("A loja está pausada", "Você não recebe pedidos novos até retomar.", NoticeStyle.WARNING, actionText = "Retomar pedidos")
    Notice("João já começou o preparo", "Atualizamos o pedido com a mudança feita em outro aparelho.", NoticeStyle.INFO)
    Notice("Senha alterada", "Os outros aparelhos vão precisar entrar de novo.", NoticeStyle.SUCCESS)
}

@Composable
internal fun QuickNoticeExamples() = Examples {
    QuickNotice("O pedido 148 não foi aceito", actionText = "Tentar de novo")
    val host = remember { SnackbarHostState() }
    LaunchedEffect(host) { host.showSnackbar("Pedido 149 salvo", duration = SnackbarDuration.Indefinite) }
    QuickNoticeHost(host)
}

@Composable
internal fun DialogExample(onClose: () -> Unit) = ConfirmDialog(
    title = "O Pix de R$ 64,80 caiu na sua conta?",
    text = "Confira no extrato do banco. Comprovante enviado pelo cliente pode ser falso.",
    confirmText = "Sim, recebi",
    dismissText = "Ainda não",
    onConfirm = onClose,
    onDismiss = onClose,
)

@Composable
internal fun SheetExample(onClose: () -> Unit) {
    var reason by remember { mutableIntStateOf(0) }
    ChoiceSheet("Cancelar o pedido 148?", "Não dá para desfazer.", onClose) {
        Notice("Você precisa devolver R$ 64,80", "Faça o Pix de volta pelo seu banco e marque aqui depois.", NoticeStyle.WARNING)
        listOf("Pedido do cliente", "Item indisponível", "Outro motivo").forEachIndexed { index, text ->
            RadioOption(text, index == reason, { reason = index })
        }
        ActionButton("Cancelar pedido", onClose, Modifier.fillMaxWidth(), style = ActionStyle.DANGER)
        ActionButton("Voltar", onClose, Modifier.fillMaxWidth(), style = ActionStyle.TEXT)
    }
}

@Composable
internal fun CardExamples() = Examples {
    ContentCard {
        Text("Marina Souza")
        ActionButton("Aceitar pedido", {}, Modifier.fillMaxWidth())
    }
    Section("Pix", trailing = { Tag("Confirmado", style = TagStyle.POSITIVE) })
    Section("Itens") { Text("1 Duplo bacon") }
    ListRow("148", "Marina Souza", "Entrega, Jardim América", isSelected = true, onClick = {}) {
        Tag("Recebido", style = TagStyle.ATTENTION)
        Text("há 2 min", style = MaterialTheme.typography.bodySmall)
    }
    ListRow("147", "Rafael Torres", "Retirada", onClick = {}) { Tag("Em preparo") }
}

@Composable
internal fun SituationExamples() = Examples {
    Situation("Tudo em dia", "Os pedidos novos aparecem aqui.", icon = Res.drawable.receipt_text)
    Situation("Não conseguimos abrir a fila", "Os pedidos estão guardados. Tente de novo em instantes.", icon = Res.drawable.cloud_off) {
        ActionButton("Tentar de novo", {})
    }
    Situation("Nada com “abacate”", "Confira o nome ou limpe a busca.") { ActionButton("Limpar busca", {}, style = ActionStyle.SECONDARY) }
    LoadingCards(count = 1)
}

@Preview
@Composable
private fun NoticePreview() = CatalogTheme(isDark = false, fontScale = 1f) { NoticeExamples() }

@Preview
@Composable
private fun SituationPreview() = CatalogTheme(isDark = true, fontScale = 1f) { SituationExamples() }
