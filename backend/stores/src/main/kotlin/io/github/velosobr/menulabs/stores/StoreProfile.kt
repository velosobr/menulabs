package io.github.velosobr.menulabs.stores

import io.github.velosobr.menulabs.common.store.StoreId
import java.util.UUID

data class StoreProfile(
    val storeId: StoreId,
    val version: Int,
    val name: String,
    val slug: String,
    val currency: String,
    val timeZone: String,
    val brandColor: String? = null,
    val logoId: UUID? = null,
    val coverId: UUID? = null,
    val whatsappPhone: String? = null,
)
