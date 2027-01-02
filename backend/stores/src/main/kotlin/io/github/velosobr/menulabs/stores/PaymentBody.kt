package io.github.velosobr.menulabs.stores

import io.github.velosobr.menulabs.shared.PaymentMethod
import jakarta.validation.constraints.Min

private const val MAX_RECEIVER_NAME = 25
private const val MAX_RECEIVER_CITY = 15

// Not data classes: their text would show the key.
class UpdatePaymentRequest(@field:Min(1) val version: Int, val payment: PaymentBody)

/** The same in the requests and in the answers to the members of the store. */
class PaymentBody(val methods: Set<PaymentMethod>, val pix: PixAccountBody?)

class PixAccountBody(val key: String, val receiverName: String, val receiverCity: String)

internal fun PaymentBody.toSettings(): PaymentSettings {
    val account = pix?.toAccount()
    val invalid = buildList {
        if (methods.isEmpty()) add("payment.methods")
        if (pix == null && PaymentMethod.PIX in methods) add("payment.pix")
        if (pix != null && account == null) addAll(pix.invalidFields().map { "payment.pix.$it" })
    }
    if (invalid.isNotEmpty()) throw invalidFields(invalid)
    return PaymentSettings(methods, account)
}

private fun PixAccountBody.toAccount(): PixAccount? =
    if (invalidFields().isEmpty()) parsePixKey(key)?.let { PixAccount(it, receiverName.trim(), receiverCity.trim()) } else null

private fun PixAccountBody.invalidFields(): List<String> = buildList {
    if (parsePixKey(key) == null) add("key")
    if (!fitsInCode(receiverName, MAX_RECEIVER_NAME)) add("receiverName")
    if (!fitsInCode(receiverCity, MAX_RECEIVER_CITY)) add("receiverCity")
}

private fun fitsInCode(text: String, maxLength: Int): Boolean = pixTextOf(text)?.let { it.length <= maxLength } ?: false

internal fun PaymentSettings.toBody() = PaymentBody(
    methods = methods.toSortedSet(),
    pix = pix?.let { PixAccountBody(it.key.value, it.receiverName, it.receiverCity) },
)
