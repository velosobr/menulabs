package io.github.velosobr.menulabs.bff.limit

import java.nio.ByteBuffer
import java.security.MessageDigest
import java.security.SecureRandom
import java.time.Duration
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.locks.ReentrantLock

private const val MAX_KEYS = 100_000
private const val KEPT_WHEN_FULL = 0.9

/** Accepts [atOnce] uses of each key, which come back one by one, [oneEvery] each. */
class RequestLimit(
    private val atOnce: Int,
    private val oneEvery: Duration,
    private val maxKeys: Int = MAX_KEYS,
    private val nanoTime: () -> Long = System::nanoTime,
) {

    private val start = nanoTime()
    private val salt = ByteArray(16).also(SecureRandom()::nextBytes)
    private val allBackAt = ConcurrentHashMap<UUID, Long>()
    private val cleaning = ReentrantLock()

    val keys: Int get() = allBackAt.size

    /** Returns null when accepted, or how long to wait. */
    fun spend(vararg key: String): Duration? {
        val now = now()
        val step = oneEvery.toNanos()
        var wait = 0L
        allBackAt.compute(hashOf(key)) { _, previous ->
            val next = maxOf(previous ?: now, now) + step
            wait = next - now - atOnce * step
            if (wait > 0) previous else next
        }
        if (allBackAt.size > maxKeys) removeKeys(now)
        return if (wait > 0) Duration.ofNanos(wait) else null
    }

    fun giveBack(vararg key: String) {
        allBackAt.computeIfPresent(hashOf(key)) { _, previous -> previous - oneEvery.toNanos() }
    }

    private fun removeKeys(now: Long) {
        if (!cleaning.tryLock()) return
        try {
            allBackAt.values.removeIf { it <= now }
            val excess = allBackAt.size - (maxKeys * KEPT_WHEN_FULL).toInt()
            if (allBackAt.size > maxKeys) allBackAt.entries.map { it.key to it.value }.sortedBy { it.second }.take(excess).forEach { allBackAt.remove(it.first) }
        } finally {
            cleaning.unlock()
        }
    }

    private fun now(): Long = nanoTime() - start

    private fun hashOf(key: Array<out String>): UUID {
        val digest = MessageDigest.getInstance("SHA-256").apply { update(salt) }
        key.forEach { part ->
            val bytes = part.toByteArray()
            digest.update(ByteBuffer.allocate(Int.SIZE_BYTES).putInt(bytes.size).array())
            digest.update(bytes)
        }
        return ByteBuffer.wrap(digest.digest()).let { UUID(it.getLong(), it.getLong()) }
    }
}
