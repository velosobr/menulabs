package io.github.velosobr.menulabs.bff.storefront.page

import org.springframework.stereotype.Component
import java.util.Locale

interface StorefrontTexts {

    val locale: Locale
    val skipToMenu: String
    val categories: String
    val madeWithMenuLabs: String
    val storeNotFound: ErrorTexts
    val pageFailed: ErrorTexts
    val tryAgain: String
    val checkout: CheckoutTexts
    val product: ProductTexts

    fun choose(product: String): String

    fun ruleOf(maximum: Int, included: Int): String

    fun ofMaximum(maximum: Int): String
}

data class ErrorTexts(val title: String, val explanation: String)

data class ProductTexts(val size: String, val chooseOne: String, val scriptsNeeded: ErrorTexts)

data class CheckoutTexts(
    val title: String,
    val back: String,
    val pickUpAt: String,
    val customer: String,
    val name: String,
    val nameMissing: String,
    val phone: String,
    val phoneHint: String,
    val phoneInvalid: String,
    val payment: String,
    val cardOnPickup: String,
    val summary: String,
    val subtotal: String,
    val pickup: String,
    val free: String,
    val total: String,
    val send: String,
    val scriptsNeeded: ErrorTexts,
    val offline: ErrorTexts,
    val unconfirmed: ErrorTexts,
    val refused: ErrorTexts,
    val received: String,
    val receivedExplanation: String,
    val order: String,
)

// TODO(be-orders): promise that trying again does not duplicate the order.
private const val MAY_BE_DUPLICATED = "Não sabemos se o pedido chegou. Se você tentar de novo, a loja pode receber dois."

@Component
class PortugueseTexts : StorefrontTexts {

    override val locale: Locale = Locale.of("pt", "BR")
    override val skipToMenu = "Pular para o cardápio"
    override val categories = "Categorias"
    override val madeWithMenuLabs = "Feito com MenuLabs, de código aberto"
    override val storeNotFound = ErrorTexts("Não achamos esta loja", "Confira o link com quem o enviou. Ele pode ter mudado.")
    override val pageFailed =
        ErrorTexts("Não conseguimos abrir o cardápio", "A falha é nossa, não do seu celular. Tente de novo em instantes.")
    override val tryAgain = "Tentar de novo"
    override val checkout = CheckoutTexts(
        title = "Finalizar pedido",
        back = "Voltar",
        pickUpAt = "Retirar em",
        customer = "Seus dados",
        name = "Nome",
        nameMissing = "Informe seu nome.",
        phone = "Celular",
        phoneHint = "A loja usa este número para falar do pedido.",
        phoneInvalid = "Informe o DDD e os 9 números.",
        payment = "Pagamento",
        cardOnPickup = "Cartão na retirada",
        summary = "Resumo",
        subtotal = "Subtotal",
        pickup = "Retirada",
        free = "Grátis",
        total = "Total",
        send = "Enviar pedido",
        scriptsNeeded = ErrorTexts("Ative o JavaScript para enviar", "Sem ele, esta página só mostra o pedido."),
        offline = ErrorTexts("Você está sem internet", MAY_BE_DUPLICATED),
        unconfirmed = ErrorTexts("Não conseguimos confirmar o pedido", MAY_BE_DUPLICATED),
        refused = ErrorTexts("O pedido não foi enviado", "Confira seus dados e tente de novo."),
        received = "Pedido recebido",
        receivedExplanation = "A loja vai confirmar em instantes.",
        order = "Pedido",
    )

    override val product = ProductTexts(
        size = "Tamanho",
        chooseOne = "Escolha 1",
        scriptsNeeded = ErrorTexts("Ative o JavaScript para montar", "Sem ele, esta página só mostra as opções."),
    )

    override fun choose(product: String) = "Escolher $product"

    override fun ruleOf(maximum: Int, included: Int) = when (included) {
        0 -> "Até $maximum"
        1 -> "Até $maximum. O mais caro é por nossa conta."
        else -> "Até $maximum. Os $included mais caros são por nossa conta."
    }

    override fun ofMaximum(maximum: Int) = "de $maximum"
}
