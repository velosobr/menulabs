package io.github.velosobr.menulabs.common.store

fun interface StoreNames {
    fun findStoreName(storeId: StoreId): String?
}
