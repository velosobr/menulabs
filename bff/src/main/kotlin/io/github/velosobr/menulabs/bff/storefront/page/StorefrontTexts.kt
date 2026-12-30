package io.github.velosobr.menulabs.bff.storefront.page

import org.springframework.stereotype.Component
import java.util.Locale

interface StorefrontTexts {

    val locale: Locale
    val storeNotFound: ErrorTexts
    val pageFailed: ErrorTexts
    val tryAgain: String
}

data class ErrorTexts(val title: String, val explanation: String)

@Component
class PortugueseTexts : StorefrontTexts {

    override val locale: Locale = Locale.of("pt", "BR")
    override val storeNotFound = ErrorTexts("Não achamos esta loja", "Confira o link com quem o enviou. Ele pode ter mudado.")
    override val pageFailed =
        ErrorTexts("Não conseguimos abrir o cardápio", "A falha é nossa, não do seu celular. Tente de novo em instantes.")
    override val tryAgain = "Tentar de novo"
}
