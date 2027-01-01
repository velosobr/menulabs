package io.github.velosobr.menulabs.common.store

fun interface StoreBlocks {

    /** The platform stopped the store. The routes with `{storeId}` already refuse it. */
    fun isBlocked(storeId: StoreId): Boolean
}

/** Published in the transaction that blocks or unblocks the store. */
data class StoreBlockChanged(val storeId: StoreId, val blocked: Boolean)
