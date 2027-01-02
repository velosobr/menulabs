package io.github.velosobr.menulabs.orders

import io.github.velosobr.menulabs.common.api.ApiError
import io.github.velosobr.menulabs.common.api.ProblemException
import io.github.velosobr.menulabs.shared.Fulfillment
import io.github.velosobr.menulabs.shared.Money
import io.github.velosobr.menulabs.shared.OrderDraft
import io.github.velosobr.menulabs.shared.OrderDraftItem
import io.github.velosobr.menulabs.shared.PaymentChoice
import io.github.velosobr.menulabs.shared.PaymentMethod
import io.github.velosobr.menulabs.shared.ProductSelection
import io.github.velosobr.menulabs.shared.SelectedOption
import jakarta.validation.Valid
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Pattern
import jakarta.validation.constraints.Size
import org.springframework.http.HttpStatus
import java.util.UUID

private const val PHONE_PATTERN = """^\+[1-9][0-9]{7,14}$"""

sealed interface OrderRequest {
    val items: List<OrderItemRequest>
    val fulfillment: Fulfillment
    val neighborhoodId: String?
    val address: AddressRequest?
    val payment: PaymentRequest
    val expectedTotal: Long
}

data class PlaceOrderRequest(
    @field:Valid override val items: List<OrderItemRequest>,
    override val fulfillment: Fulfillment,
    override val neighborhoodId: String?,
    @field:Valid override val address: AddressRequest?,
    override val payment: PaymentRequest,
    override val expectedTotal: Long,
    @field:Valid val customer: CustomerRequest,
) : OrderRequest

data class CreateManualOrderRequest(
    @field:Valid override val items: List<OrderItemRequest>,
    override val fulfillment: Fulfillment,
    override val neighborhoodId: String?,
    @field:Valid override val address: AddressRequest?,
    override val payment: PaymentRequest,
    override val expectedTotal: Long,
    @field:Valid val customer: ManualCustomerRequest,
) : OrderRequest

data class OrderItemRequest(
    val productId: String,
    val variantId: String?,
    val options: List<SelectedOptionRequest> = emptyList(),
    val quantity: Int,
    @field:Size(max = 200) val note: String?,
)

data class SelectedOptionRequest(val groupId: String, val optionId: String, val quantity: Int)

data class AddressRequest(
    @field:NotBlank @field:Size(max = 120) val street: String,
    @field:NotBlank @field:Size(max = 20) val number: String,
    @field:Size(max = 80) val complement: String?,
    @field:Size(max = 80) val neighborhood: String?,
    @field:Size(max = 200) val reference: String?,
)

data class PaymentRequest(val method: PaymentMethod, val changeFor: Long?)

data class CustomerRequest(
    @field:NotBlank @field:Size(max = 80) val name: String,
    @field:Pattern(regexp = PHONE_PATTERN) val phone: String,
)

data class ManualCustomerRequest(
    @field:NotBlank @field:Size(max = 80) val name: String,
    @field:Pattern(regexp = PHONE_PATTERN) val phone: String?,
)

internal fun PlaceOrderRequest.toNewOrder() = toNewOrder(Customer(customer.name, customer.phone), registeredBy = null)

internal fun CreateManualOrderRequest.toNewOrder(registeredBy: UUID) = toNewOrder(Customer(customer.name, customer.phone), registeredBy)

private fun OrderRequest.toNewOrder(customer: Customer, registeredBy: UUID?): NewOrder {
    if (fulfillment == Fulfillment.DELIVERY && address == null) {
        throw ProblemException(HttpStatus.BAD_REQUEST, "VALIDATION_FAILED", listOf(ApiError("INVALID_FIELD", "address")))
    }
    return NewOrder(
        draft = OrderDraft(
            items = items.map { it.toDraftItem() },
            fulfillment = fulfillment,
            neighborhoodId = neighborhoodId,
            payment = PaymentChoice(payment.method, payment.changeFor?.let(::Money)),
            expectedTotal = Money(expectedTotal),
        ),
        customer = customer,
        address = address?.toAddress(),
        notes = items.mapIndexedNotNull { position, item -> item.note.trimToNull()?.let { position to it } }.toMap(),
        registeredBy = registeredBy,
    )
}

private fun OrderItemRequest.toDraftItem() = OrderDraftItem(
    productId = productId,
    selection = ProductSelection(variantId, options.map { SelectedOption(it.groupId, it.optionId, it.quantity) }),
    quantity = quantity,
)

private fun AddressRequest.toAddress() = DeliveryAddress(
    street = street.trim(),
    number = number.trim(),
    complement = complement.trimToNull(),
    neighborhood = neighborhood.trimToNull(),
    reference = reference.trimToNull(),
)

internal fun String?.trimToNull(): String? = this?.trim()?.ifEmpty { null }
