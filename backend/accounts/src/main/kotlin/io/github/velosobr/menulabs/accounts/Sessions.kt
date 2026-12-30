package io.github.velosobr.menulabs.accounts

import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Duration
import java.time.Instant
import java.time.temporal.ChronoUnit
import java.util.UUID

private val IDLE_LIFETIME: Duration = Duration.ofDays(60)

class IssuedSession(val accessToken: String, val refreshToken: String?)

@Service
class Sessions(private val sessionRepository: SessionRepository, private val accessTokens: AccessTokens) {

    @Transactional
    fun openSession(userId: UserId): IssuedSession {
        val now = Instant.now().truncatedTo(ChronoUnit.MILLIS)
        val session = Session(UUID.randomUUID(), userId, authenticatedAt = now, expiresAt = now + IDLE_LIFETIME)
        val refreshToken = newRefreshToken()
        sessionRepository.deleteExpiredSessions(userId, now)
        sessionRepository.insertSession(session)
        sessionRepository.insertRefreshToken(session.id, hashOf(refreshToken), now)
        return IssuedSession(accessTokens.issueAccessToken(session, now), refreshToken)
    }
}
