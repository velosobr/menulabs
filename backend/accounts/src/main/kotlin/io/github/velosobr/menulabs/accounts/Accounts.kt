package io.github.velosobr.menulabs.accounts

import io.github.velosobr.menulabs.common.api.ApiError
import io.github.velosobr.menulabs.common.api.ProblemException
import org.springframework.context.ApplicationEventPublisher
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.transaction.support.TransactionOperations
import java.time.Instant
import java.util.Locale
import java.util.UUID

@Service
class Accounts(
    private val accountRepository: AccountRepository,
    private val passwordRule: PasswordRule,
    private val passwordHasher: PasswordHasher,
    private val sessions: Sessions,
    private val transactions: TransactionOperations,
    private val eventPublisher: ApplicationEventPublisher,
) {

    fun registerAccount(name: String, email: String, password: String): IssuedSession {
        if (passwordRule.isTooCommon(password, email)) {
            throw ProblemException(HttpStatus.BAD_REQUEST, "VALIDATION_FAILED", listOf(ApiError("PASSWORD_TOO_COMMON", "password")))
        }
        val account = Account(UserId(UUID.randomUUID()), name, normalizeEmail(email))
        val passwordHash = passwordHasher.hashPassword(password)
        return transactions.execute {
            if (!accountRepository.insertAccount(account, passwordHash, Instant.now())) {
                throw ProblemException(HttpStatus.CONFLICT, "EMAIL_UNAVAILABLE")
            }
            eventPublisher.publishEvent(AccountRegistered(account.id))
            sessions.openSession(account.id)
        }
    }

    fun signIn(email: String, password: String): IssuedSession {
        val credentials = accountRepository.findCredentials(normalizeEmail(email))
        val matches = passwordHasher.matchesPassword(password, credentials?.passwordHash)
        if (credentials == null || !matches) throw invalidCredentials()
        return sessions.openSession(credentials.userId)
    }

    fun confirmPassword(userId: UserId, sessionId: UUID, password: String): IssuedSession {
        if (!passwordHasher.matchesPassword(password, accountRepository.findPasswordHash(userId))) throw invalidCredentials()
        return sessions.renewAuthentication(sessionId) ?: throw ProblemException(HttpStatus.UNAUTHORIZED, "UNAUTHORIZED")
    }

    private fun normalizeEmail(email: String): String = email.lowercase(Locale.ROOT)
}

internal fun invalidCredentials() = ProblemException(HttpStatus.UNPROCESSABLE_CONTENT, "INVALID_CREDENTIALS")
