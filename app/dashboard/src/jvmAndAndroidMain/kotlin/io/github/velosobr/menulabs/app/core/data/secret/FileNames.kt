package io.github.velosobr.menulabs.app.core.data.secret

import java.security.MessageDigest

private const val LENGTH = 16

internal fun fileNameOf(name: String): String =
    MessageDigest.getInstance("SHA-256").digest(name.encodeToByteArray()).joinToString("") { "%02x".format(it) }.take(LENGTH)
