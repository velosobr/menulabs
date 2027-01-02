package io.github.velosobr.menulabs.bff.storefront.page

import org.springframework.stereotype.Component
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale

interface StorefrontTexts {

    val locale: Locale
    val skipToMenu: String
    val categories: String
    val madeWithMenuLabs: String
    val storeNotFound: ErrorTexts
    val pageFailed: ErrorTexts
    val tryAgain: String
    val store: StoreTexts
    val checkout: CheckoutTexts
    val product: ProductTexts
    val cart: CartTexts

    fun choose(product: String): String

    fun ruleOf(minimum: Int, maximum: Int, included: Int): String

    fun forSize(size: String): String

    fun ofMaximum(maximum: Int): String

    fun chooseMore(minimum: Int, maximum: Int): String

    fun tooMany(maximum: Int): String

    fun add(option: String): String

    fun increase(what: String): String

    fun decrease(what: String): String
}

data class ErrorTexts(val title: String, val explanation: String)

interface StoreTexts {

    val invitation: String
    val open: String
    val closed: String
    val paused: String
    val closedWithoutOpening: String
    val orderWhenOpen: String
    val pausedNotice: ErrorTexts
    val freeDelivery: String
    val onlyPickup: String
    val soldOut: String
    val emptyMenu: ErrorTexts

    fun openUntil(time: LocalTime): String

    fun opensAt(opening: LocalDateTime, today: LocalDate): String

    fun delivery(fee: String): String

    fun deliveryFrom(fee: String): String

    fun minimumOrder(value: String): String

    fun priceFrom(value: String): String
}

data class ProductTexts(
    val size: String,
    val required: String,
    val soldOut: ErrorTexts,
    val seeMenu: String,
    val lostChoices: ErrorTexts,
    val removed: String,
    val understood: String,
    val note: String,
    val noteExample: String,
    val quantity: String,
    val add: String,
    val save: String,
    val notKept: ErrorTexts,
    val scriptsNeeded: ErrorTexts,
)

/** The scripts replace each `{name}`. */
data class CartTexts(
    val open: String,
    val title: String,
    val empty: ErrorTexts,
    val note: String,
    val edit: String,
    val remove: String,
    val removed: String,
    val undo: String,
    val addMore: String,
    val delivery: String,
    val belowMinimum: ErrorTexts,
    val belowMinimumWithoutPickup: ErrorTexts,
    val tooMany: ErrorTexts,
    val soldOut: String,
    val oneSoldOut: ErrorTexts,
    val manySoldOut: ErrorTexts,
    val invalidChoice: String,
    val invalidChoices: ErrorTexts,
    val lostNote: String,
    val oldPrice: String,
    val priceWentUp: ErrorTexts,
    val priceWentDown: ErrorTexts,
    val manyPrices: ErrorTexts,
    val closed: String,
    val paused: ErrorTexts,
    val keptHere: String,
    val goOn: String,
    val goOnWhenOpen: String,
    val goOnWhenResumed: String,
    val scriptsNeeded: ErrorTexts,
)

data class DialogTexts(val title: String, val explanation: String, val stay: String, val goOn: String)

/** Why the total is not the one that the customer saw. */
data class ChangeTexts(
    val wentUp: String,
    val wentDown: String,
    val oneEnded: String,
    val manyEnded: String,
    val fee: String,
    val many: String,
)

data class PaymentText(val name: String, val explanation: String, val onDelivery: String, val onPickup: String)

/** The scripts replace each `{name}`. */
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
    val remember: String,
    val remembered: ErrorTexts,
    val forget: String,
    val howToReceive: String,
    val delivery: String,
    val address: String,
    val neighborhood: String,
    val chooseNeighborhood: String,
    val neighborhoodMissing: String,
    val neighborhoodFee: String,
    val street: String,
    val streetMissing: String,
    val number: String,
    val numberMissing: String,
    val complement: String,
    val reference: String,
    val payment: String,
    val payments: Map<PaymentMethod, PaymentText>,
    val change: String,
    val changeHint: String,
    val changeTooLow: String,
    val wrongField: String,
    val wrongFields: String,
    val summary: String,
    val subtotal: String,
    val pickup: String,
    val free: String,
    val total: String,
    val send: String,
    val scriptsNeeded: ErrorTexts,
    val lostNote: ErrorTexts,
    val review: String,
    val alreadySent: DialogTexts,
    val noPayment: ErrorTexts,
    val neighborhoodGone: ErrorTexts,
    val neighborhoodGoneWithoutPickup: ErrorTexts,
    val neighborhoodGoneError: String,
    val pickUpInstead: String,
    val totalChanged: DialogTexts,
    val changes: ChangeTexts,
    val closed: DialogTexts,
    val paused: DialogTexts,
    val waitOneMinute: ErrorTexts,
    val waitMinutes: ErrorTexts,
    val offline: ErrorTexts,
    val unconfirmed: ErrorTexts,
    val refused: ErrorTexts,
    val received: String,
    val receivedExplanation: String,
    val deliverySent: String,
    val order: String,
)

private const val NOT_DUPLICATED = "Não sabemos se o pedido chegou. Tente de novo: ele não será duplicado."

private val portuguese: Locale = Locale.of("pt", "BR")

@Component
class PortugueseTexts : StorefrontTexts {

    override val locale: Locale = portuguese
    override val skipToMenu = "Pular para o cardápio"
    override val categories = "Categorias"
    override val madeWithMenuLabs = "Feito com MenuLabs, de código aberto"
    override val storeNotFound = ErrorTexts("Não achamos esta loja", "Confira o link com quem o enviou. Ele pode ter mudado.")
    override val pageFailed =
        ErrorTexts("Não conseguimos abrir o cardápio", "A falha é nossa, não do seu celular. Tente de novo em instantes.")
    override val tryAgain = "Tentar de novo"
    override val store = PortugueseStoreTexts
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
        remember = "Lembrar meus dados neste aparelho",
        remembered = ErrorTexts("Dados lembrados neste aparelho", "Confira se continuam certos."),
        forget = "Apagar deste aparelho",
        howToReceive = "Como receber",
        delivery = "Entrega",
        address = "Endereço",
        neighborhood = "Bairro",
        chooseNeighborhood = "Escolha o bairro",
        neighborhoodMissing = "Informe o bairro.",
        neighborhoodFee = "Entrega neste bairro: {fee}",
        street = "Rua",
        streetMissing = "Informe a rua.",
        number = "Número",
        numberMissing = "Informe o número, ou s/n.",
        complement = "Complemento (opcional)",
        reference = "Ponto de referência (opcional)",
        payment = "Pagamento",
        payments = mapOf(
            PaymentMethod.PIX to PaymentText("Pix", "Pague pelo código na próxima tela", "Pix, a loja ainda não confirmou", "Pix, a loja ainda não confirmou"),
            PaymentMethod.CASH to PaymentText("Dinheiro", "Pague ao receber", "Dinheiro na entrega", "Dinheiro na retirada"),
            PaymentMethod.CARD to PaymentText("Cartão", "Débito ou crédito, na maquininha da loja", "Cartão na entrega", "Cartão na retirada"),
        ),
        change = "Troco para quanto? (opcional)",
        changeHint = "Seu troco será {change}.",
        changeTooLow = "Informe {total} ou mais.",
        wrongField = "Corrija 1 campo para enviar",
        wrongFields = "Corrija {count} campos para enviar",
        summary = "Resumo",
        subtotal = "Subtotal",
        pickup = "Retirada",
        free = "Grátis",
        total = "Total",
        send = "Enviar pedido",
        scriptsNeeded = ErrorTexts("Ative o JavaScript para enviar", "Sem ele, esta página não mostra o que você escolheu."),
        lostNote = ErrorTexts("Uma observação não ficou guardada", "Reveja o pedido para escrever de novo: {names}."),
        review = "Rever pedido",
        alreadySent = DialogTexts(
            "A loja já tem seu pedido anterior",
            "Ele chegou antes da queda, sem o que você mudou agora. Para mudar esse pedido, fale com a loja.",
            "Não enviar outro",
            "Enviar outro pedido",
        ),
        noPayment = ErrorTexts("A loja ainda não recebe pedidos por aqui", "Falta ela definir as formas de pagamento."),
        neighborhoodGone = ErrorTexts("Sem entrega em {name}", "Escolha outro bairro ou retire na loja."),
        neighborhoodGoneWithoutPickup = ErrorTexts("Sem entrega em {name}", "Escolha outro bairro."),
        neighborhoodGoneError = "A loja não entrega mais neste bairro.",
        pickUpInstead = "Retirar na loja",
        totalChanged = DialogTexts("O total agora é {total}", "{reason} Antes, o total era {before}.", "Rever pedido", "Enviar por {total}"),
        changes = ChangeTexts(
            wentUp = "{names} subiu {difference} enquanto você finalizava.",
            wentDown = "{names} desceu {difference} enquanto você finalizava.",
            oneEnded = "{names} acabou enquanto você finalizava e não vai no pedido.",
            manyEnded = "{names} acabaram enquanto você finalizava e não vão no pedido.",
            fee = "A taxa de entrega mudou enquanto você finalizava.",
            many = "O pedido mudou enquanto você finalizava.",
        ),
        closed = DialogTexts("A loja acabou de fechar", "Seu pedido fica guardado neste aparelho, e você envia quando ela abrir.", "Ver cardápio", "Guardar pedido"),
        paused = DialogTexts("A loja pausou os pedidos", "Seu pedido fica guardado neste aparelho, e você envia quando ela voltar.", "Ver cardápio", "Guardar pedido"),
        waitOneMinute = ErrorTexts("Espere 1 minuto para enviar", "Recebemos muitas tentativas seguidas. Seus dados continuam aqui."),
        waitMinutes = ErrorTexts("Espere {minutes} minutos para enviar", "Recebemos muitas tentativas seguidas. Seus dados continuam aqui."),
        offline = ErrorTexts("Você está sem internet", NOT_DUPLICATED),
        unconfirmed = ErrorTexts("Não conseguimos confirmar o pedido", NOT_DUPLICATED),
        refused = ErrorTexts("O pedido não foi enviado", "Confira seus dados e tente de novo."),
        received = "Pedido recebido",
        receivedExplanation = "A loja vai confirmar em instantes.",
        deliverySent = "Entrega no endereço que você informou",
        order = "Pedido",
    )

    override val product = ProductTexts(
        size = "Tamanho",
        required = "Obrigatório",
        soldOut = ErrorTexts("Este produto acabou", "Escolha outro produto do cardápio."),
        seeMenu = "Ver cardápio",
        lostChoices = ErrorTexts("Parte da sua escolha acabou", "O resto continua como você deixou."),
        removed = "Tiramos",
        understood = "Entendi",
        note = "Alguma observação?",
        noteExample = "Ex.: sem cebola",
        quantity = "quantidade",
        add = "Adicionar",
        save = "Salvar",
        notKept = ErrorTexts("Não conseguimos guardar o item", "Este navegador bloqueia o armazenamento. Libere nas configurações ou abra a loja em outro navegador."),
        scriptsNeeded = ErrorTexts("Ative o JavaScript para montar", "Sem ele, esta página só mostra as opções."),
    )

    override val cart = CartTexts(
        open = "Ver carrinho",
        title = "Seu pedido",
        empty = ErrorTexts("Seu pedido começa no cardápio", "Escolha um produto e ele aparece aqui."),
        note = "Observação: {note}",
        edit = "Editar {name}",
        remove = "Remover {name}",
        removed = "{name} saiu do pedido",
        undo = "Desfazer",
        addMore = "Adicionar mais itens",
        delivery = "Entrega",
        belowMinimum =
            ErrorTexts("Faltam {missing} para a entrega", "O mínimo é {minimum} em produtos. Para retirar na loja, não há mínimo."),
        belowMinimumWithoutPickup = ErrorTexts("Faltam {missing} para a entrega", "O mínimo é {minimum} em produtos."),
        tooMany = ErrorTexts("Seu pedido tem itens demais", "O limite é de {max} itens diferentes. Retire {excess} para continuar."),
        soldOut = "Acabou agora",
        oneSoldOut = ErrorTexts("Um item acabou", "{names} saiu do total e não vai no pedido."),
        manySoldOut = ErrorTexts("Alguns itens acabaram", "{names} saíram do total e não vão no pedido."),
        invalidChoice = "Esta escolha não vale mais",
        invalidChoices = ErrorTexts("Falta rever uma escolha", "Edite para incluir no pedido: {names}."),
        lostNote = "A observação não ficou guardada. Edite para escrever de novo.",
        oldPrice = "Antes: {before}",
        priceWentUp = ErrorTexts("Um preço mudou", "{names} subiu {difference}. O total já está atualizado."),
        priceWentDown = ErrorTexts("Um preço mudou", "{names} desceu {difference}. O total já está atualizado."),
        manyPrices = ErrorTexts("Alguns preços mudaram", "O total já está atualizado."),
        closed = "A loja fechou",
        paused = ErrorTexts("A loja pausou os pedidos", "O envio volta quando a loja retomar"),
        keptHere = "Seu pedido fica guardado neste aparelho.",
        goOn = "Continuar",
        goOnWhenOpen = "Envio quando abrir",
        goOnWhenResumed = "Envio quando a loja voltar",
        scriptsNeeded = ErrorTexts("Ative o JavaScript para ver seu pedido", "Sem ele, esta página não mostra o que você escolheu."),
    )

    override fun choose(product: String) = "Escolher $product"

    override fun ruleOf(minimum: Int, maximum: Int, included: Int): String {
        val limits = when (minimum) {
            0 -> "Até $maximum"
            maximum -> "Escolha $maximum"
            else -> "Escolha de $minimum a $maximum"
        }
        return when (included) {
            0 -> limits
            maximum -> "$limits. Já no preço."
            1 -> "$limits. O mais caro é por nossa conta."
            else -> "$limits. Os $included mais caros são por nossa conta."
        }
    }

    override fun forSize(size: String) = "$size: "

    override fun ofMaximum(maximum: Int) = "de $maximum"

    override fun chooseMore(minimum: Int, maximum: Int): String {
        val options = if (minimum == 1) "1 opção" else "$minimum opções"
        return if (minimum == maximum) "Escolha $options para continuar." else "Escolha pelo menos $options para continuar."
    }

    override fun tooMany(maximum: Int) = "Agora o limite é $maximum. Retire"

    override fun add(option: String) = "Adicionar $option"

    override fun increase(what: String) = "Aumentar $what"

    override fun decrease(what: String) = "Diminuir $what"
}

object PortugueseStoreTexts : StoreTexts {

    private val weekday = DateTimeFormatter.ofPattern("EEEE", portuguese)
    private val date = DateTimeFormatter.ofPattern("d 'de' MMMM", portuguese)

    override val invitation = "Veja o cardápio e faça seu pedido."
    override val open = "Aberto"
    override val closed = "Fechado"
    override val paused = "Pausado"
    override val closedWithoutOpening = "A loja está fechada"
    override val orderWhenOpen = "Você já pode montar o pedido e enviar quando a loja abrir."
    override val pausedNotice =
        ErrorTexts("A loja pausou os pedidos", "Você pode montar o pedido. O envio volta quando a loja retomar.")
    override val freeDelivery = "Entrega grátis"
    override val onlyPickup = "Só retirada"
    override val soldOut = "Esgotado"
    override val emptyMenu =
        ErrorTexts("O cardápio está chegando", "A loja ainda está cadastrando os produtos. Volte em breve.")

    override fun openUntil(time: LocalTime) = "Aberto até ${time.text}"

    override fun opensAt(opening: LocalDateTime, today: LocalDate): String {
        val day = when (ChronoUnit.DAYS.between(today, opening.toLocalDate())) {
            0L -> "hoje"
            1L -> "amanhã"
            in 2L..6L -> weekday.format(opening)
            else -> "em ${date.format(opening)}"
        }
        val preposition = if (opening.hour <= 1) "à" else "às"
        return "Abre $day $preposition ${opening.toLocalTime().text}"
    }

    override fun delivery(fee: String) = "Entrega $fee"

    override fun deliveryFrom(fee: String) = "Entrega a partir de $fee"

    override fun minimumOrder(value: String) = "Mínimo $value"

    override fun priceFrom(value: String) = "A partir de $value"

    private val LocalTime.text: String get() = if (minute == 0) "${hour}h" else "${hour}h${minute.toString().padStart(2, '0')}"
}
