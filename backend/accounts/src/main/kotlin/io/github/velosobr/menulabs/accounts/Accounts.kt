package io.github.velosobr.menulabs.accounts

import io.github.velosobr.menulabs.common.api.ProblemException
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
) {

    fun registerAccount(name: String, email: String, password: String): IssuedSession {
        passwordRule.requireUncommon(password, email, field = "password")
        val account = Account(UserId(UUID.randomUUID()), name, normalizeEmail(email))
        val passwordHash = passwordHasher.hashPassword(password)
        return transactions.execute {
            if (!accountRepository.insertAccount(account, passwordHash, Instant.now())) {
                throw emailUnavailable()
            }
            sessions.openSession(account.id)
        }
    }

    fun signIn(email: String, password: String): IssuedSession {
        val credentials = accountRepository.findCredentials(normalizeEmail(email))
        val matches = passwordHasher.matchesPassword(password, credentials?.passwordHash)
        if (credentials == null || !matches) throw invalidCredentials()
        return openSessionWhilePasswordIsTheSame(credentials)
    }

    private fun openSessionWhilePasswordIsTheSame(credentials: Credentials): IssuedSession = transactions.execute {
        if (accountRepository.lockPasswordHash(credentials.userId) != credentials.passwordHash) throw invalidCredentials()
        sessions.openSession(credentials.userId)
    }

    fun confirmPassword(userId: UserId, sessionId: UUID, password: String): IssuedSession {
        if (!passwordHasher.matchesPassword(password, accountRepository.findPasswordHash(userId))) throw invalidCredentials()
        return sessions.renewAuthentication(sessionId) ?: throw ProblemException(HttpStatus.UNAUTHORIZED, "UNAUTHORIZED")
    }
}

internal fun normalizeEmail(email: String): String = email.lowercase(Locale.ROOT)

internal fun emailUnavailable() = ProblemException(HttpStatus.CONFLICT, "EMAIL_UNAVAILABLE")

internal fun invalidCredentials() = ProblemException(HttpStatus.UNPROCESSABLE_CONTENT, "INVALID_CREDENTIALS")
