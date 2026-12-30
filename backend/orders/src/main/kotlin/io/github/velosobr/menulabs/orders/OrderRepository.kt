package io.github.velosobr.menulabs.orders

import io.github.velosobr.menulabs.common.store.StoreId
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Repository
import java.time.ZoneOffset

@Repository
class OrderRepository(private val jdbcClient: JdbcClient) {

    fun nextOrderNumber(storeId: StoreId): Int = jdbcClient.sql(
        """
        INSERT INTO orders.store_counters AS counters (store_id, last_order_number) VALUES (?, 1)
        ON CONFLICT (store_id) DO UPDATE SET last_order_number = counters.last_order_number + 1
        RETURNING last_order_number
        """,
    ).param(storeId.value).query(Int::class.java).single()

    fun insertOrder(storeId: StoreId, order: Order) {
        jdbcClient.sql(
            """
            INSERT INTO orders.orders (
                store_id, id, number, version, status, fulfillment, placed_at, customer_name, customer_phone,
                currency, subtotal, delivery_fee, total, payment_method, payment_status, change_for
            ) VALUES (
                :storeId, :id, :number, :version, :status, :fulfillment, :placedAt, :customerName, :customerPhone,
                :currency, :subtotal, :deliveryFee, :total, :paymentMethod, :paymentStatus, :changeFor
            )
            """,
        )
            .param("storeId", storeId.value)
            .param("id", order.id)
            .param("number", order.number)
            .param("version", order.version)
            .param("status", order.status.name)
            .param("fulfillment", order.fulfillment.name)
            .param("placedAt", order.placedAt.atOffset(ZoneOffset.UTC))
            .param("customerName", order.customer.name)
            .param("customerPhone", order.customer.phone)
            .param("currency", order.currency)
            .param("subtotal", order.subtotal.minorUnits)
            .param("deliveryFee", order.deliveryFee.minorUnits)
            .param("total", order.total.minorUnits)
            .param("paymentMethod", order.payment.method.name)
            .param("paymentStatus", order.payment.status.name)
            .param("changeFor", order.payment.changeFor?.minorUnits)
            .update()
        order.items.forEachIndexed { position, item -> insertItem(storeId, order, position, item) }
    }

    private fun insertItem(storeId: StoreId, order: Order, position: Int, item: OrderItem) {
        jdbcClient.sql(
            """
            INSERT INTO orders.order_items (store_id, order_id, position, product_id, product_name, quantity, unit_price, total)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?)
            """,
        )
            .params(
                storeId.value,
                order.id,
                position,
                item.productId,
                item.productName,
                item.quantity,
                item.unitPrice.minorUnits,
                item.total.minorUnits,
            )
            .update()
    }
}
