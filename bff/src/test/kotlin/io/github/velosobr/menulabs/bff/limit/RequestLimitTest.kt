package io.github.velosobr.menulabs.bff.limit

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.time.Duration
import java.util.concurrent.Callable
import java.util.concurrent.Executors

class RequestLimitTest {

    private var now = Long.MAX_VALUE - Duration.ofSeconds(90).toNanos()
    private val limit = newLimit()

    @Test
    fun `after the limit each use comes back alone, and the wait is exact`() {
        repeat(5) { assertNull(limit.spend("a")) }
        assertEquals(Duration.ofMinutes(1), limit.spend("a"))

        pass(Duration.ofSeconds(59))
        assertEquals(Duration.ofSeconds(1), limit.spend("a"))

        pass(Duration.ofSeconds(1))
        assertNull(limit.spend("a"))
        assertEquals(Duration.ofMinutes(1), limit.spend("a"))
    }

    @Test
    fun `a refused use does not make the wait longer`() {
        repeat(5) { limit.spend("a") }
        repeat(100) { assertEquals(Duration.ofMinutes(1), limit.spend("a")) }
    }

    @Test
    fun `a long rest gives back the limit and no more`() {
        limit.spend("a")
        pass(Duration.ofDays(1))

        assertEquals(5, (1..20).count { limit.spend("a") == null })
    }

    @Test
    fun `a use given back can be spent again`() {
        repeat(5) { limit.spend("a") }
        limit.giveBack("a")

        assertNull(limit.spend("a"))
        assertNotNull(limit.spend("a"))
    }

    @Test
    fun `each key has its own count, and the parts of a key do not mix`() {
        repeat(5) { limit.spend("ab", "c") }

        assertNotNull(limit.spend("ab", "c"))
        assertNull(limit.spend("a", "bc"))
        assertNull(limit.spend("abc"))
        assertNull(limit.spend("c", "ab"))
    }

    @Test
    fun `simultaneous uses do not pass the limit`() {
        val accepted = Executors.newVirtualThreadPerTaskExecutor().use { executor ->
            List(500) { executor.submit(Callable { limit.spend("a") == null }) }.count { it.get() }
        }

        assertEquals(5, accepted)
    }

    @Test
    fun `invented keys do not free who is blocked, nor fill the memory`() {
        val small = newLimit(maxKeys = 100)
        repeat(5) { small.spend("blocked") }

        repeat(10_000) { small.spend("invented $it") }

        assertNotNull(small.spend("blocked"))
        assertTrue(small.keys <= 100) { "${small.keys}" }
    }

    @Test
    fun `keys that rested leave the memory`() {
        val small = newLimit(maxKeys = 100)
        repeat(100) { small.spend("old $it") }
        pass(Duration.ofMinutes(1))

        small.spend("new")

        assertEquals(1, small.keys)
    }

    @Test
    fun `the key is not kept as text`() {
        limit.spend("beatriz@example.com")

        val field = RequestLimit::class.java.getDeclaredField("allBackAt").apply { isAccessible = true }
        assertFalse("${field.get(limit)}".contains("beatriz"))
    }

    private fun newLimit(maxKeys: Int = 1000) = RequestLimit(atOnce = 5, oneEvery = Duration.ofMinutes(1), maxKeys) { now }

    private fun pass(time: Duration) {
        now += time.toNanos()
    }
}
