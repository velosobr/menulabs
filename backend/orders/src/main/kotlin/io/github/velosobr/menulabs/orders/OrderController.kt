package io.github.velosobr.menulabs.orders

import io.github.velosobr.menulabs.common.store.StoreId
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController
import java.util.UUID

@RestController
@RequestMapping("/stores/{storeId}")
class OrderController(private val orderPlacement: OrderPlacement) {

    // TODO(be-auth): check that the caller may use the store.
    @PostMapping("/orders")
    @ResponseStatus(HttpStatus.CREATED)
    fun placeOrder(@PathVariable storeId: UUID, @Valid @RequestBody request: PlaceOrderRequest): OrderResponse =
        orderPlacement.placeOrder(StoreId(storeId), request.toDraft(), request.customer.toCustomer()).toResponse()
}
