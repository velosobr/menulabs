package io.github.velosobr.menulabs.orders

import io.github.velosobr.menulabs.common.store.StoreId
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController
import java.security.Principal
import java.util.UUID

@RestController
@RequestMapping("/stores/{storeId}")
class OrderController(
    private val orderPlacement: OrderPlacement,
    private val orderLifecycle: OrderLifecycle,
    private val requestKeys: RequestKeys,
) {

    /** Sending the same request again, with the same key, returns the order that was saved, which the store may have rejected. */
    @PostMapping("/orders")
    @ResponseStatus(HttpStatus.CREATED)
    fun placeOrder(
        @PathVariable storeId: UUID,
        @RequestHeader("Idempotency-Key") idempotencyKey: UUID,
        @Valid @RequestBody request: PlaceOrderRequest,
    ): OrderResponse {
        val key = requestKeys.keyOf(idempotencyKey, OrderSource.STOREFRONT, request)
        return orderPlacement.placeOrder(StoreId(storeId), request.toNewOrder(), key).toResponse().forCustomer()
    }

    /** An order that came by phone or chat. It ignores the hours, the pause and the minimum, and starts as `ACCEPTED`. */
    @PostMapping("/manual-orders")
    @ResponseStatus(HttpStatus.CREATED)
    fun createManualOrder(
        member: Principal,
        @PathVariable storeId: UUID,
        @RequestHeader("Idempotency-Key") idempotencyKey: UUID,
        @Valid @RequestBody request: CreateManualOrderRequest,
    ): OrderResponse {
        val key = requestKeys.keyOf(idempotencyKey, OrderSource.MANUAL, request)
        return orderPlacement.placeOrder(StoreId(storeId), request.toNewOrder(member.accountId), key).toResponse()
    }

    @GetMapping("/orders/{orderId}")
    fun getOrder(@PathVariable storeId: UUID, @PathVariable orderId: UUID): OrderResponse =
        orderLifecycle.findOrder(StoreId(storeId), orderId).toResponse()

    /** Asking for the current status succeeds and changes nothing, so it is safe to repeat. */
    @PutMapping("/orders/{orderId}/status")
    fun updateOrderStatus(
        member: Principal,
        @PathVariable storeId: UUID,
        @PathVariable orderId: UUID,
        @Valid @RequestBody request: UpdateOrderStatusRequest,
    ): OrderResponse = orderLifecycle.changeStatus(StoreId(storeId), orderId, request.toWantedStatus(), member.accountId).toResponse()

    private val Principal.accountId: UUID get() = UUID.fromString(name)
}
