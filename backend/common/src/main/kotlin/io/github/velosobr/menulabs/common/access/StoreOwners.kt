package io.github.velosobr.menulabs.common.access

import io.github.velosobr.menulabs.common.store.StoreId
import java.util.UUID

fun interface StoreOwners {

    /** Call it in the transaction that creates the store. An account at the limit answers `STORE_LIMIT_REACHED`. */
    fun addOwner(storeId: StoreId, accountId: UUID)
}
