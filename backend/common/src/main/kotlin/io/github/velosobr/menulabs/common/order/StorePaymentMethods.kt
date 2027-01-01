package io.github.velosobr.menulabs.common.order

import io.github.velosobr.menulabs.common.store.StoreId
import io.github.velosobr.menulabs.shared.PaymentMethod

fun interface StorePaymentMethods {

    /** Has `PIX` only when the store has a key to receive it. */
    fun findPaymentMethods(storeId: StoreId): Set<PaymentMethod>
}
