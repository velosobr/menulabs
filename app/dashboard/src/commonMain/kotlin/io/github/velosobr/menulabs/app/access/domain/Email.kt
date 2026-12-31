package io.github.velosobr.menulabs.app.access.domain

private val email = Regex("""[^\s@]+@[^\s@]+\.[^\s@]+""")

internal fun isEmail(text: String): Boolean = email.matches(text)
