package io.github.velosobr.menulabs.app.orders.data.dto

import kotlinx.serialization.Serializable

@Serializable
internal data class UpdateOrderStatusDto(val status: String, val confirmPayment: Boolean = false)

@Serializable
internal data class UpdatePaymentStatusDto(val status: String)
