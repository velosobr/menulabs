package io.github.velosobr.menulabs.common.store

fun interface StoreLinks {

    /** Finds the store by its current link or by an old one. */
    fun findStoreId(slug: String): StoreId?
}
