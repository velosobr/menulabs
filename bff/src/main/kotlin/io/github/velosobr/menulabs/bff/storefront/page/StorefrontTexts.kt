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

    fun choose(product: String): String
}

data class ErrorTexts(val title: String, val explanation: String)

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

    override fun choose(product: String) = "Escolher $product"
}
