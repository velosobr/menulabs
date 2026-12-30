package io.github.velosobr.menulabs.orders

import io.github.velosobr.menulabs.shared.Fulfillment
import io.github.velosobr.menulabs.shared.Money
import io.github.velosobr.menulabs.shared.OrderStatus
import io.github.velosobr.menulabs.shared.PaymentMethod
import io.github.velosobr.menulabs.shared.PaymentStatus
import java.time.Instant
import java.util.UUID

data class Order(
    val id: UUID,
    val number: Int,
    val version: Int,
    val status: OrderStatus,
    val fulfillment: Fulfillment,
    val placedAt: Instant,
    val customer: Customer,
    val items: List<OrderItem>,
    val currency: String,
    val subtotal: Money,
    val deliveryFee: Money,
    val total: Money,
    val payment: OrderPayment,
)

data class Customer(val name: String, val phone: String)

data class OrderItem(
    val productId: String,
    val productName: String,
    val quantity: Int,
    val unitPrice: Money,
    val total: Money,
)

data class OrderPayment(val method: PaymentMethod, val status: PaymentStatus, val changeFor: Money?)
