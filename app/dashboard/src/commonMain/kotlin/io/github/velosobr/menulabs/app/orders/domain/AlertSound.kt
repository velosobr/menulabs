package io.github.velosobr.menulabs.app.orders.domain

interface AlertSound {
    /** Plays once, and stops at once when cancelled. Without a sound output, it returns in silence. */
    suspend fun play()
}
