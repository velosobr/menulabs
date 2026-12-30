package io.github.velosobr.menulabs.common.access

import io.github.velosobr.menulabs.common.store.StoreId

fun interface StoreAccess {
    fun ofCurrentCaller(storeId: StoreId): CallerAccess
}

/** Can be asked again, from any thread, while a connection stays open. */
fun interface CallerAccess {
    fun isAllowed(): Boolean
}
