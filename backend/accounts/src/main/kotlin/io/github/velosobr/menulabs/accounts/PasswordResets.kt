package io.github.velosobr.menulabs.accounts

import io.github.velosobr.menulabs.common.api.ProblemException
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.transaction.support.TransactionOperations
import java.time.Instant

@Service
class PasswordResets(
    private val accountRepository: AccountRepository,
    private val tokenRepository: PasswordResetTokenRepository,
    private val emailChangeRepository: EmailChangeRepository,
    private val sessionRepository: SessionRepository,
    private val passwordRule: PasswordRule,
    private val passwordHasher: PasswordHasher,
    private val transactions: TransactionOperations,
) {

    fun resetPassword(token: String, newPassword: String) {
        val tokenHash = hashOf(token)
        val account = tokenRepository.findTokenOwner(tokenHash, Instant.now())?.let(accountRepository::findAccount) ?: throw invalidToken()
        passwordRule.requireUncommon(newPassword, account.email, field = "newPassword")
        val passwordHash = passwordHasher.hashPassword(newPassword)

        transactions.executeWithoutResult {
            accountRepository.lockAccount(account.email)
            tokenRepository.findTokenOwner(tokenHash, Instant.now()) ?: throw invalidToken()
            accountRepository.updatePasswordHash(account.id, passwordHash)
            tokenRepository.deleteTokens(account.id)
            emailChangeRepository.deleteChange(account.id)
            sessionRepository.deleteSessions(account.id)
        }
    }

    private fun invalidToken() = ProblemException(HttpStatus.UNPROCESSABLE_CONTENT, "RESET_TOKEN_INVALID")
}
