package io.github.velosobr.menulabs.app.orders.presentation

import androidx.compose.runtime.Composable
import io.github.velosobr.menulabs.app.core.domain.ApiError
import io.github.velosobr.menulabs.app.core.presentation.message
import io.github.velosobr.menulabs.app.orders.domain.Fulfillment
import io.github.velosobr.menulabs.app.orders.domain.Order
import io.github.velosobr.menulabs.app.orders.domain.OrderStatus
import io.github.velosobr.menulabs.app.resources.Res
import io.github.velosobr.menulabs.app.resources.bike
import io.github.velosobr.menulabs.app.resources.elapsed_hours
import io.github.velosobr.menulabs.app.resources.elapsed_hours_and_minutes
import io.github.velosobr.menulabs.app.resources.elapsed_minutes
import io.github.velosobr.menulabs.app.resources.elapsed_now
import io.github.velosobr.menulabs.app.resources.order_accepted
import io.github.velosobr.menulabs.app.resources.order_cancelled
import io.github.velosobr.menulabs.app.resources.order_completed
import io.github.velosobr.menulabs.app.resources.order_delivery
import io.github.velosobr.menulabs.app.resources.order_delivery_to
import io.github.velosobr.menulabs.app.resources.order_out_for_delivery
import io.github.velosobr.menulabs.app.resources.order_pickup
import io.github.velosobr.menulabs.app.resources.order_preparing
import io.github.velosobr.menulabs.app.resources.order_ready
import io.github.velosobr.menulabs.app.resources.order_received
import io.github.velosobr.menulabs.app.resources.order_rejected
import io.github.velosobr.menulabs.app.resources.orders_failed_text
import io.github.velosobr.menulabs.app.resources.shopping_bag
import kotlin.time.Instant
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

internal val OrderStatus.label: StringResource?
    get() = when (this) {
        OrderStatus.RECEIVED -> Res.string.order_received
        OrderStatus.ACCEPTED -> Res.string.order_accepted
        OrderStatus.PREPARING -> Res.string.order_preparing
        OrderStatus.READY -> Res.string.order_ready
        OrderStatus.OUT_FOR_DELIVERY -> Res.string.order_out_for_delivery
        OrderStatus.COMPLETED -> Res.string.order_completed
        OrderStatus.REJECTED -> Res.string.order_rejected
        OrderStatus.CANCELLED -> Res.string.order_cancelled
        OrderStatus.UNKNOWN -> null
    }

internal val OrderStatus.needsAction: Boolean
    get() = this == OrderStatus.RECEIVED || this == OrderStatus.REJECTED || this == OrderStatus.CANCELLED

internal val Fulfillment.icon: DrawableResource?
    get() = when (this) {
        Fulfillment.DELIVERY -> Res.drawable.bike
        Fulfillment.PICKUP -> Res.drawable.shopping_bag
        Fulfillment.UNKNOWN -> null
    }

internal val ApiError.ordersMessage: StringResource
    get() = when (this) {
        ApiError.APP_UPDATE_REQUIRED, ApiError.UNAUTHORIZED, ApiError.FORBIDDEN, ApiError.NOT_FOUND -> message
        else -> Res.string.orders_failed_text
    }

@Composable
internal fun fulfillmentText(order: Order): String? = when (order.fulfillment) {
    Fulfillment.DELIVERY -> order.neighborhood?.let { stringResource(Res.string.order_delivery_to, it) }
        ?: stringResource(Res.string.order_delivery)
    Fulfillment.PICKUP -> stringResource(Res.string.order_pickup)
    Fulfillment.UNKNOWN -> null
}

@Composable
internal fun elapsedText(since: Instant, now: Instant): String {
    val elapsed = (now - since).inWholeMinutes.coerceAtLeast(0).toInt()
    val (hours, minutes) = elapsed / 60 to elapsed % 60
    return when {
        elapsed == 0 -> stringResource(Res.string.elapsed_now)
        hours == 0 -> stringResource(Res.string.elapsed_minutes, minutes)
        minutes == 0 -> stringResource(Res.string.elapsed_hours, hours)
        else -> stringResource(Res.string.elapsed_hours_and_minutes, hours, minutes)
    }
}
