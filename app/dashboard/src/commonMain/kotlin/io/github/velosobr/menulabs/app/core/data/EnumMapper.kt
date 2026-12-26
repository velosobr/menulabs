package io.github.velosobr.menulabs.app.core.data

internal inline fun <reified E : Enum<E>> String.toEnumOr(fallback: E): E =
    enumValues<E>().find { it.name == this } ?: fallback
