package io.github.velosobr.menulabs.accounts

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.security.crypto.argon2.Argon2PasswordEncoder
import org.springframework.security.crypto.password.PasswordEncoder
import java.util.concurrent.Semaphore

private const val SALT_BYTES = 16
private const val HASH_BYTES = 32
private const val PARALLELISM = 1
private const val MEMORY_KIB = 19_456
private const val ITERATIONS = 2

@Configuration(proxyBeanMethods = false)
class PasswordHasherConfig {

    @Bean
    fun passwordHasher() = PasswordHasher(
        Argon2PasswordEncoder(SALT_BYTES, HASH_BYTES, PARALLELISM, MEMORY_KIB, ITERATIONS),
        maxConcurrentHashes = Runtime.getRuntime().availableProcessors(),
    )
}

class PasswordHasher(private val encoder: PasswordEncoder, maxConcurrentHashes: Int) {

    private val slots = Semaphore(maxConcurrentHashes, true)
    private val hashOfNobody = hashPassword("no account has this password")

    fun hashPassword(password: String): String = inSlot { checkNotNull(encoder.encode(password)) }

    fun matchesPassword(password: String, hash: String?): Boolean =
        inSlot { encoder.matches(password, hash ?: hashOfNobody) } && hash != null

    private fun <T> inSlot(block: () -> T): T {
        slots.acquire()
        try {
            return block()
        } finally {
            slots.release()
        }
    }
}
