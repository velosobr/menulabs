package io.github.velosobr.menulabs.orders

import io.github.velosobr.menulabs.common.api.ApiError
import io.github.velosobr.menulabs.common.api.ProblemException
import io.github.velosobr.menulabs.common.api.ruleViolation
import io.github.velosobr.menulabs.common.api.toApiErrors
import io.github.velosobr.menulabs.common.menu.StoreMenus
import io.github.velosobr.menulabs.common.order.StoreOrderRules
import io.github.velosobr.menulabs.common.store.StoreAvailability
import io.github.velosobr.menulabs.common.store.StoreId
import io.github.velosobr.menulabs.common.store.StoreTransactions
import io.github.velosobr.menulabs.shared.OrderDraft
import io.github.velosobr.menulabs.shared.OrderPrice
import io.github.velosobr.menulabs.shared.OrderSettings
import io.github.velosobr.menulabs.shared.OrderStatus
import io.github.velosobr.menulabs.shared.PaymentStatus
import io.github.velosobr.menulabs.shared.Product
import io.github.velosobr.menulabs.shared.Validated
import io.github.velosobr.menulabs.shared.priceOrder
import org.springframework.context.ApplicationEventPublisher
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import java.time.Instant
import java.time.temporal.ChronoUnit
import java.util.UUID

@Service
class OrderPlacement(
    private val storeTransactions: StoreTransactions,
    private val storeMenus: StoreMenus,
    private val storeOrderRules: StoreOrderRules,
    private val orderRepository: OrderRepository,
    private val orderChangeRepository: OrderChangeRepository,
    private val eventPublisher: ApplicationEventPublisher,
) {

    fun placeOrder(storeId: StoreId, draft: OrderDraft, customer: Customer): Order = storeTransactions.inStore(storeId) {
        val rules = storeOrderRules.findOrderRules(storeId, at = Instant.now()) ?: throw ProblemException(HttpStatus.NOT_FOUND, "NOT_FOUND")
        val products = storeMenus.findProducts(storeId, draft.items.map { it.productId }.toSet()).associateBy { it.id }
        val price = acceptedPrice(priceOrder(draft, rules.settings.withoutDelivery(), products), rules.availability)
        val order = newOrder(orderRepository.nextOrderNumber(storeId), draft, customer, rules.currency, price, products)
        orderRepository.insertOrder(storeId, order)
        orderChangeRepository.insertChange(storeId, order.id)
        eventPublisher.publishEvent(OrderChanged(storeId))
        order
    }

    private fun acceptedPrice(price: Validated<OrderPrice>, availability: StoreAvailability): OrderPrice {
        val problems = listOfNotNull(availability.toProblem()) + (price as? Validated.Invalid)?.errors.orEmpty().toApiErrors()
        if (price is Validated.Valid && problems.isEmpty()) return price.value
        throw ruleViolation(problems)
    }

    /** `params` only carries numbers, so the instant goes in seconds. */
    private fun StoreAvailability.toProblem(): ApiError? =
        reason?.let { ApiError(it.name, params = listOfNotNull(nextOpening).associate { opening -> "nextOpening" to opening.epochSecond }) }

    // TODO(be-orders): remove when the order keeps the address of the customer.
    private fun OrderSettings.withoutDelivery() = copy(delivery = null)

    private fun newOrder(
        number: Int,
        draft: OrderDraft,
        customer: Customer,
        currency: String,
        price: OrderPrice,
        products: Map<String, Product>,
    ) = Order(
        id = UUID.randomUUID(),
        number = number,
        version = 1,
        status = OrderStatus.RECEIVED,
        fulfillment = draft.fulfillment,
        placedAt = Instant.now().truncatedTo(ChronoUnit.MILLIS),
        customer = customer,
        items = draft.items.zip(price.items) { item, itemPrice ->
            OrderItem(item.productId, products.getValue(item.productId).name, item.quantity, itemPrice.unitPrice, itemPrice.total)
        },
        currency = currency,
        subtotal = price.subtotal,
        deliveryFee = price.deliveryFee,
        total = price.total,
        payment = OrderPayment(draft.payment.method, PaymentStatus.PENDING, draft.payment.changeFor),
    )
}
