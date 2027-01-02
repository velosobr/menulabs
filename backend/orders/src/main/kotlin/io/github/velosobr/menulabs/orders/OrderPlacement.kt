package io.github.velosobr.menulabs.orders

import io.github.velosobr.menulabs.common.api.ApiError
import io.github.velosobr.menulabs.common.api.ProblemException
import io.github.velosobr.menulabs.common.api.ruleViolation
import io.github.velosobr.menulabs.common.api.toApiErrors
import io.github.velosobr.menulabs.common.menu.StoreMenus
import io.github.velosobr.menulabs.common.order.OrderRules
import io.github.velosobr.menulabs.common.order.StoreOrderRules
import io.github.velosobr.menulabs.common.store.StoreAvailability
import io.github.velosobr.menulabs.common.store.StoreId
import io.github.velosobr.menulabs.common.store.StoreTransactions
import io.github.velosobr.menulabs.orders.OrderStep.StatusStep
import io.github.velosobr.menulabs.shared.Money
import io.github.velosobr.menulabs.shared.OrderPrice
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
    private val orderKeyRepository: OrderKeyRepository,
    private val trackingCodeRepository: TrackingCodeRepository,
    private val orderChangeRepository: OrderChangeRepository,
    private val eventPublisher: ApplicationEventPublisher,
) {

    fun placeOrder(storeId: StoreId, request: NewOrder, key: RequestKey): Order = storeTransactions.inStore(storeId) {
        orderKeyRepository.lockKey(storeId, key.value)
        findSavedOrder(storeId, key) ?: saveOrder(storeId, request, key)
    }

    private fun findSavedOrder(storeId: StoreId, key: RequestKey): Order? {
        val saved = orderKeyRepository.findSavedRequest(storeId, key.value) ?: return null
        if (!key.hash.contentEquals(saved.hash)) throw ProblemException(HttpStatus.UNPROCESSABLE_CONTENT, "IDEMPOTENCY_KEY_REUSED")
        return orderRepository.findOrders(storeId, setOf(saved.orderId)).single()
    }

    private fun saveOrder(storeId: StoreId, request: NewOrder, key: RequestKey): Order {
        val currentRules = storeOrderRules.findOrderRules(storeId, at = Instant.now()) ?: throw ProblemException(HttpStatus.NOT_FOUND, "NOT_FOUND")
        val rules = if (request.source == OrderSource.MANUAL) currentRules.forManualOrder() else currentRules
        val products = storeMenus.findProducts(storeId, request.draft.items.map { it.productId }.toSet()).associateBy { it.id }
        val price = acceptedPrice(priceOrder(request.draft, rules.settings, products), rules.availability)
        val order = request.toOrder(orderRepository.nextOrderNumber(storeId), rules, price, products)
        orderRepository.insertOrder(storeId, order, key)
        trackingCodeRepository.insertCode(order.trackingCode, storeId)
        orderChangeRepository.insertChange(storeId, order.id)
        eventPublisher.publishEvent(OrderChanged(storeId))
        return orderRepository.findOrders(storeId, setOf(order.id)).single()
    }

    private fun OrderRules.forManualOrder() =
        copy(settings = settings.copy(minimumOrder = Money.ZERO), availability = StoreAvailability())

    private fun acceptedPrice(price: Validated<OrderPrice>, availability: StoreAvailability): OrderPrice {
        val problems = listOfNotNull(availability.toProblem()) + (price as? Validated.Invalid)?.errors.orEmpty().toApiErrors()
        if (price is Validated.Valid && problems.isEmpty()) return price.value
        throw ruleViolation(problems)
    }

    /** `params` only carries numbers, so the instant goes in seconds. */
    private fun StoreAvailability.toProblem(): ApiError? =
        reason?.let { ApiError(it.name, params = listOfNotNull(nextOpening).associate { opening -> "nextOpening" to opening.epochSecond }) }

    private fun NewOrder.toOrder(number: Int, rules: OrderRules, price: OrderPrice, products: Map<String, Product>): Order {
        val placedAt = Instant.now().truncatedTo(ChronoUnit.MILLIS)
        return Order(
            id = UUID.randomUUID(),
            trackingCode = newTrackingCode(),
            number = number,
            version = if (source == OrderSource.MANUAL) 2 else 1,
            source = source,
            status = if (source == OrderSource.MANUAL) OrderStatus.ACCEPTED else OrderStatus.RECEIVED,
            fulfillment = draft.fulfillment,
            placedAt = placedAt,
            customer = customer,
            address = copyAddress(rules.settings),
            items = copyItems(price, products),
            currency = rules.currency,
            subtotal = price.subtotal,
            deliveryFee = price.deliveryFee,
            total = price.total,
            payment = OrderPayment(draft.payment.method, PaymentStatus.PENDING, draft.payment.changeFor),
            events = firstEvents(placedAt),
        )
    }

    private fun NewOrder.firstEvents(placedAt: Instant): List<OrderEvent> {
        val author = registeredBy?.let(OrderAuthor::member) ?: OrderAuthor.CUSTOMER
        val received = OrderEvent(placedAt, author, StatusStep(from = null, to = OrderStatus.RECEIVED))
        return if (source == OrderSource.MANUAL) {
            listOf(received, OrderEvent(placedAt, author, StatusStep(OrderStatus.RECEIVED, OrderStatus.ACCEPTED)))
        } else {
            listOf(received)
        }
    }
}
