package io.github.velosobr.menulabs.orders

import io.github.velosobr.menulabs.common.store.StoreId
import io.github.velosobr.menulabs.shared.Fulfillment
import io.github.velosobr.menulabs.shared.Money
import io.github.velosobr.menulabs.shared.OrderStatus
import io.github.velosobr.menulabs.shared.PaymentMethod
import io.github.velosobr.menulabs.shared.PaymentStatus
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Repository
import java.sql.ResultSet
import java.time.OffsetDateTime
import java.time.ZoneOffset
import java.util.UUID

// Written in the query, because with parameters PostgreSQL does not use the partial index.
private const val IS_OPEN = "status NOT IN ('COMPLETED', 'REJECTED', 'CANCELLED')"

@Repository
class OrderRepository(
    private val jdbcClient: JdbcClient,
    private val orderDocuments: OrderDocuments,
    private val orderEventRepository: OrderEventRepository,
) {

    fun nextOrderNumber(storeId: StoreId): Int = jdbcClient.sql(
        """
        INSERT INTO orders.store_counters AS counters (store_id, last_order_number) VALUES (?, 1)
        ON CONFLICT (store_id) DO UPDATE SET last_order_number = counters.last_order_number + 1
        RETURNING last_order_number
        """,
    ).param(storeId.value).query(Int::class.java).single()

    fun insertOrder(storeId: StoreId, order: Order, key: RequestKey) {
        jdbcClient.sql(
            """
            INSERT INTO orders.orders (
                store_id, id, number, version, source, status, fulfillment, placed_at, customer_name, customer_phone, address,
                currency, subtotal, delivery_fee, total, payment_method, payment_status, change_for,
                tracking_code, idempotency_key, request_hash
            ) VALUES (
                :storeId, :id, :number, :version, :source, :status, :fulfillment, :placedAt, :customerName, :customerPhone, CAST(:address AS jsonb),
                :currency, :subtotal, :deliveryFee, :total, :paymentMethod, :paymentStatus, :changeFor,
                :trackingCode, :idempotencyKey, :requestHash
            )
            """,
        )
            .param("storeId", storeId.value)
            .param("id", order.id)
            .param("number", order.number)
            .param("version", order.version)
            .param("source", order.source.name)
            .param("status", order.status.name)
            .param("fulfillment", order.fulfillment.name)
            .param("placedAt", order.placedAt.atOffset(ZoneOffset.UTC))
            .param("customerName", order.customer.name)
            .param("customerPhone", order.customer.phone)
            .param("address", order.address?.let(orderDocuments::writeAddress))
            .param("currency", order.currency)
            .param("subtotal", order.subtotal.minorUnits)
            .param("deliveryFee", order.deliveryFee.minorUnits)
            .param("total", order.total.minorUnits)
            .param("paymentMethod", order.payment.method.name)
            .param("paymentStatus", order.payment.status.name)
            .param("changeFor", order.payment.changeFor?.minorUnits)
            .param("trackingCode", order.trackingCode)
            .param("idempotencyKey", key.value)
            .param("requestHash", key.hash)
            .update()
        order.items.forEachIndexed { position, item -> insertItem(storeId, order, position, item) }
        orderEventRepository.insertEvents(storeId, order.id, order.events)
    }

    fun findOpenOrders(storeId: StoreId): List<Order> = withDetails(
        storeId,
        jdbcClient.sql("SELECT * FROM orders.orders WHERE store_id = :storeId AND $IS_OPEN ORDER BY number")
            .param("storeId", storeId.value)
            .query { row, _ -> row.toOrder() }
            .list(),
    )

    fun findOrders(storeId: StoreId, ids: Set<UUID>): List<Order> {
        if (ids.isEmpty()) return emptyList()
        val orders = jdbcClient.sql("SELECT * FROM orders.orders WHERE store_id = :storeId AND id IN (:ids)")
            .param("storeId", storeId.value)
            .param("ids", ids)
            .query { row, _ -> row.toOrder() }
            .list()
        return withDetails(storeId, orders)
    }

    fun findOrderByCode(storeId: StoreId, trackingCode: String): Order? = withDetails(
        storeId,
        jdbcClient.sql("SELECT * FROM orders.orders WHERE store_id = :storeId AND tracking_code = :trackingCode")
            .param("storeId", storeId.value)
            .param("trackingCode", trackingCode)
            .query { row, _ -> row.toOrder() }
            .list(),
    ).singleOrNull()

    /** The change that comes second waits here, and then reads what the first one left. */
    fun lockOrder(storeId: StoreId, orderId: UUID) {
        jdbcClient.waitForLock {
            sql("SELECT id FROM orders.orders WHERE store_id = ? AND id = ? FOR NO KEY UPDATE").params(storeId.value, orderId).query { _, _ -> }.list()
        }
    }

    fun updateStatuses(storeId: StoreId, orderId: UUID, status: OrderStatus, paymentStatus: PaymentStatus) {
        jdbcClient.sql("UPDATE orders.orders SET status = ?, payment_status = ?, version = version + 1 WHERE store_id = ? AND id = ?")
            .params(status.name, paymentStatus.name, storeId.value, orderId)
            .update()
    }

    private fun withDetails(storeId: StoreId, orders: List<Order>): List<Order> {
        if (orders.isEmpty()) return emptyList()
        val items = jdbcClient.sql("SELECT * FROM orders.order_items WHERE store_id = :storeId AND order_id IN (:ids) ORDER BY position")
            .param("storeId", storeId.value)
            .param("ids", orders.map { it.id })
            .query { row, _ -> row.getObject("order_id", UUID::class.java) to row.toItem() }
            .list()
            .groupBy({ it.first }, { it.second })
        val events = orderEventRepository.findEvents(storeId, orders.map { it.id })
        return orders.map { it.copy(items = items.getValue(it.id), events = events[it.id].orEmpty()) }
    }

    private fun insertItem(storeId: StoreId, order: Order, position: Int, item: OrderItem) {
        jdbcClient.sql(
            """
            INSERT INTO orders.order_items (
                store_id, order_id, position, product_id, product_name, variant_name, quantity, unit_price, total, note, groups
            ) VALUES (
                :storeId, :orderId, :position, :productId, :productName, :variantName, :quantity, :unitPrice, :total, :note, CAST(:groups AS jsonb)
            )
            """,
        )
            .param("storeId", storeId.value)
            .param("orderId", order.id)
            .param("position", position)
            .param("productId", item.productId)
            .param("productName", item.productName)
            .param("variantName", item.variantName)
            .param("quantity", item.quantity)
            .param("unitPrice", item.unitPrice.minorUnits)
            .param("total", item.total.minorUnits)
            .param("note", item.note)
            .param("groups", orderDocuments.writeGroups(item.groups))
            .update()
    }

    private fun ResultSet.toOrder() = Order(
        id = getObject("id", UUID::class.java),
        trackingCode = getString("tracking_code"),
        number = getInt("number"),
        version = getInt("version"),
        source = OrderSource.valueOf(getString("source")),
        status = OrderStatus.valueOf(getString("status")),
        fulfillment = Fulfillment.valueOf(getString("fulfillment")),
        placedAt = getObject("placed_at", OffsetDateTime::class.java).toInstant(),
        customer = Customer(getString("customer_name"), getString("customer_phone")),
        address = getString("address")?.let(orderDocuments::readAddress),
        items = emptyList(),
        currency = getString("currency"),
        subtotal = Money(getLong("subtotal")),
        deliveryFee = Money(getLong("delivery_fee")),
        total = Money(getLong("total")),
        payment = OrderPayment(
            method = PaymentMethod.valueOf(getString("payment_method")),
            status = PaymentStatus.valueOf(getString("payment_status")),
            changeFor = getObject("change_for", Long::class.javaObjectType)?.let(::Money),
        ),
        events = emptyList(),
    )

    private fun ResultSet.toItem() = OrderItem(
        productId = getString("product_id"),
        productName = getString("product_name"),
        variantName = getString("variant_name"),
        quantity = getInt("quantity"),
        unitPrice = Money(getLong("unit_price")),
        total = Money(getLong("total")),
        note = getString("note"),
        groups = orderDocuments.readGroups(getString("groups")),
    )
}
