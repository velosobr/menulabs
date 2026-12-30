package io.github.velosobr.menulabs.accounts

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.springframework.security.crypto.password.PasswordEncoder
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicInteger

class PasswordHasherTest {

    @Test
    fun `every character of a long password counts`() {
        val hasher = PasswordHasherConfig().passwordHasher()
        val hash = hasher.hashPassword("a".repeat(99) + "b")

        assertTrue(hasher.matchesPassword("a".repeat(99) + "b", hash))
        assertFalse(hasher.matchesPassword("a".repeat(99) + "c", hash))
    }

    @Test
    fun `no password matches an account that does not exist`() {
        assertFalse(PasswordHasherConfig().passwordHasher().matchesPassword("no account has this password", null))
    }

    @Test
    fun `a burst of requests hashes a few passwords at a time`() {
        val encoder = CountingEncoder()
        val hasher = PasswordHasher(encoder, maxConcurrentHashes = 2)

        Executors.newVirtualThreadPerTaskExecutor().use { executor ->
            repeat(20) { executor.submit { hasher.matchesPassword("password", "hash") } }
        }

        assertEquals(2, encoder.mostAtOnce.get())
    }
}

private class CountingEncoder : PasswordEncoder {

    private val running = AtomicInteger()
    val mostAtOnce = AtomicInteger()

    override fun encode(rawPassword: CharSequence?): String = "hash"

    override fun matches(rawPassword: CharSequence?, encodedPassword: String?): Boolean {
        mostAtOnce.accumulateAndGet(running.incrementAndGet(), ::maxOf)
        Thread.sleep(20)
        running.decrementAndGet()
        return true
    }
}
