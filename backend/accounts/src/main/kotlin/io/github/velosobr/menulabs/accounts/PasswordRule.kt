package io.github.velosobr.menulabs.accounts

import org.springframework.core.io.ClassPathResource
import org.springframework.stereotype.Component
import java.util.Locale

@Component
class PasswordRule {

    private val commonPasswords: Set<String> =
        ClassPathResource("accounts/common-passwords.txt").inputStream.bufferedReader().use { it.readLines().toSet() }

    fun isTooCommon(password: String, email: String): Boolean {
        val lowercase = password.lowercase(Locale.ROOT)
        return lowercase in commonPasswords || lowercase == email.lowercase(Locale.ROOT) || lowercase.toSet().size == 1
    }
}
