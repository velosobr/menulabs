package io.github.velosobr.menulabs.common.store

import java.time.Instant

data class StoreAvailability(val reason: ClosedReason? = null, val nextOpening: Instant? = null) {
    val open: Boolean get() = reason == null
}

enum class ClosedReason { STORE_CLOSED, STORE_PAUSED }
