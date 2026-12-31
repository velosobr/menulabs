package io.github.velosobr.menulabs.accounts

import io.github.velosobr.menulabs.common.api.ApiError
import io.github.velosobr.menulabs.common.api.ProblemException
import org.springframework.core.io.ClassPathResource
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Component
import java.util.Locale

@Component
class PasswordRule {

    private val commonPasswords: Set<String> =
        ClassPathResource("accounts/common-passwords.txt").inputStream.bufferedReader().use { it.readLines().toSet() }

    fun requireUncommon(password: String, email: String, field: String) {
        if (isTooCommon(password, email)) {
            throw ProblemException(HttpStatus.BAD_REQUEST, "VALIDATION_FAILED", listOf(ApiError("PASSWORD_TOO_COMMON", field)))
        }
    }

    private fun isTooCommon(password: String, email: String): Boolean {
        val lowercase = password.lowercase(Locale.ROOT)
        return lowercase in commonPasswords || lowercase == email.lowercase(Locale.ROOT) || lowercase.toSet().size == 1
    }
}
