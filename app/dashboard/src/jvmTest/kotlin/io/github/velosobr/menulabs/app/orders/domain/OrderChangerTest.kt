package io.github.velosobr.menulabs.app.orders.domain

import io.github.velosobr.menulabs.app.core.domain.ApiError
import io.github.velosobr.menulabs.app.core.domain.ApiResult
import io.github.velosobr.menulabs.app.orders.FakeOrderServer
import io.github.velosobr.menulabs.app.orders.STORE
import io.github.velosobr.menulabs.app.orders.movedTo
import io.github.velosobr.menulabs.app.orders.orderOf
import io.github.velosobr.menulabs.app.orders.request
import kotlin.time.Clock
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertInstanceOf
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.EnumSource

class OrderChangerTest {

    private val server = FakeOrderServer(Clock.System).apply { save(orderOf(1)) }
    private val accept = orderOf(1).request(OrderAction.ACCEPT)

    @Test
    fun `brings the order of the answer`() = runTest {
        assertEquals(OrderStatus.ACCEPTED, assertInstanceOf(ChangeResult.Done::class.java, change()).order.status)
        assertEquals(listOf(accept), server.changeRequests)
    }

    @Test
    fun `a conflict is never a success, and brings how the order is`() = runTest {
        server.save(orderOf(1).movedTo(OrderStatus.REJECTED, "João"))
        server.onChange = { ApiResult.Failure(ApiError.ORDER_CONFLICT) }

        val result = assertInstanceOf(ChangeResult.ChangedElsewhere::class.java, change())

        assertEquals(OrderStatus.REJECTED, result.order?.status)
        assertEquals("João", result.order?.events?.last()?.actor)
    }

    @Test
    fun `a conflict with an order that is already where the person wanted is a success`() = runTest {
        server.save(orderOf(1).movedTo(OrderStatus.ACCEPTED, "João"))
        server.onChange = { ApiResult.Failure(ApiError.ORDER_CONFLICT) }

        assertInstanceOf(ChangeResult.Done::class.java, change())
    }

    @Test
    fun `a conflict that cannot be read again is still a conflict`() = runTest {
        server.onChange = { ApiResult.Failure(ApiError.ORDER_CONFLICT) }
        server.canReadOrders = false

        assertEquals(ChangeResult.ChangedElsewhere(null), change())
    }

    @ParameterizedTest
    @EnumSource(ApiError::class, names = ["NETWORK", "INVALID_RESPONSE", "SERVICE_UNAVAILABLE", "UNKNOWN"])
    fun `asks the server when the answer is lost`(error: ApiError) = runTest {
        server.onChange = { ApiResult.Failure(error) }
        assertEquals(OrderStatus.RECEIVED, assertInstanceOf(ChangeResult.NotDone::class.java, change()).order.status)

        server.canReadOrders = false
        assertEquals(ChangeResult.Unanswered, change())

        server.canReadOrders = true
        server.onChange = { server.apply(it).let { ApiResult.Failure(error) } }
        assertEquals(OrderStatus.ACCEPTED, assertInstanceOf(ChangeResult.Done::class.java, change()).order.status)
        assertEquals(3, server.changeRequests.size)
    }

    @ParameterizedTest
    @EnumSource(ApiError::class, names = ["TOO_MANY_REQUESTS", "FORBIDDEN", "STORE_BLOCKED", "NOT_FOUND", "APP_UPDATE_REQUIRED", "UNAUTHORIZED"])
    fun `says why the server refused`(error: ApiError) = runTest {
        server.onChange = { ApiResult.Failure(error) }

        assertEquals(ChangeResult.Refused(error), change())
    }

    private suspend fun change() = OrderChanger(server, STORE).change(accept)
}
