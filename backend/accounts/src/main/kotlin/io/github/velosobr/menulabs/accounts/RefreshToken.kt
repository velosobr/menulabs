package io.github.velosobr.menulabs.accounts

import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64

private const val PREFIX = "mlr_"
private const val RANDOM_BYTES = 32

private val random = SecureRandom()

internal fun newRefreshToken(): String =
    PREFIX + Base64.getUrlEncoder().withoutPadding().encodeToString(ByteArray(RANDOM_BYTES).also(random::nextBytes))

internal fun hashOf(refreshToken: String): ByteArray = MessageDigest.getInstance("SHA-256").digest(refreshToken.toByteArray())
