package io.github.velosobr.menulabs.accounts

import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64

private const val REFRESH_PREFIX = "mlr_"
private const val PASSWORD_RESET_PREFIX = "mlp_"
private const val RANDOM_BYTES = 32

private val random = SecureRandom()

internal fun newRefreshToken(): String = REFRESH_PREFIX + randomText()

internal fun newPasswordResetToken(): String = PASSWORD_RESET_PREFIX + randomText()

internal fun hashOf(token: String): ByteArray = MessageDigest.getInstance("SHA-256").digest(token.toByteArray())

private fun randomText(): String =
    Base64.getUrlEncoder().withoutPadding().encodeToString(ByteArray(RANDOM_BYTES).also(random::nextBytes))
