package io.github.velosobr.menulabs.accounts

import org.slf4j.LoggerFactory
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

    private val logger = LoggerFactory.getLogger(javaClass)

    @Transactional
    fun openSession(userId: UserId): IssuedSession {
        val now = currentInstant()
        val session = Session(UUID.randomUUID(), userId, authenticatedAt = now, expiresAt = now + IDLE_LIFETIME)
        sessionRepository.deleteExpiredSessions(userId, now)
        sessionRepository.insertSession(session)
        return issueTokens(session, previousHash = null, now)
    }

    /** Returns null when the token is not valid. An exception here would undo the end of the session. */
    @Transactional
    fun renewSession(refreshToken: String): IssuedSession? {
        val now = currentInstant()
        val token = sessionRepository.findRefreshToken(hashOf(refreshToken)) ?: return null
        val session = sessionRepository.findSessionForUpdate(token.sessionId)?.takeIf { it.expiresAt > now } ?: return null

        val isRepeated = token.hash.contentEquals(session.lastUsedTokenHash)
        val isNext = token.previousHash.contentEquals(session.lastUsedTokenHash)
        if (!isRepeated && !isNext) {
            logger.warn("An old refresh token was used again. Its session ended")
            sessionRepository.deleteSession(session.id)
            return null
        }
        sessionRepository.updateSession(session.id, lastUsedTokenHash = token.hash, expiresAt = now + IDLE_LIFETIME)
        sessionRepository.deleteOldRefreshTokens(session.id, createdBefore = now - IDLE_LIFETIME, except = token.hash)
        return issueTokens(session, previousHash = token.hash, now)
    }

    @Transactional
    fun renewAuthentication(sessionId: UUID): IssuedSession? {
        val now = currentInstant()
        return sessionRepository.updateAuthenticatedAt(sessionId, now)
            ?.let { IssuedSession(accessTokens.issueAccessToken(it, now), refreshToken = null) }
    }

    @Transactional
    fun endSession(refreshToken: String) {
        sessionRepository.findRefreshToken(hashOf(refreshToken))?.let { sessionRepository.deleteSession(it.sessionId) }
    }

    private fun issueTokens(session: Session, previousHash: ByteArray?, now: Instant): IssuedSession {
        val refreshToken = newRefreshToken()
        sessionRepository.insertRefreshToken(StoredRefreshToken(hashOf(refreshToken), session.id, previousHash, now))
        return IssuedSession(accessTokens.issueAccessToken(session, now), refreshToken)
    }

    private fun currentInstant(): Instant = Instant.now().truncatedTo(ChronoUnit.MILLIS)
}
