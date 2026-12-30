package io.github.velosobr.menulabs.accounts

import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.security.oauth2.core.OAuth2Error
import org.springframework.security.oauth2.core.OAuth2ErrorCodes
import org.springframework.security.oauth2.core.OAuth2TokenValidator
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult
import org.springframework.security.oauth2.jose.jws.MacAlgorithm
import org.springframework.security.oauth2.jwt.Jwt
import org.springframework.security.oauth2.jwt.JwtClaimsSet
import org.springframework.security.oauth2.jwt.JwtDecoder
import org.springframework.security.oauth2.jwt.JwtEncoder
import org.springframework.security.oauth2.jwt.JwtEncoderParameters
import org.springframework.security.oauth2.jwt.JwtTimestampValidator
import org.springframework.security.oauth2.jwt.JwsHeader
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder
import org.springframework.stereotype.Component
import java.time.Duration
import java.time.Instant
import java.util.UUID
import javax.crypto.SecretKey
import javax.crypto.spec.SecretKeySpec

private const val MIN_KEY_BYTES = 32
private const val SESSION_CLAIM = "sid"
private const val AUTHENTICATED_AT_CLAIM = "auth_time"

internal val ACCESS_TOKEN_LIFETIME: Duration = Duration.ofMinutes(15)

@ConfigurationProperties("menulabs.auth")
class AuthProperties(val signingKey: String = "", val storeAccessCheck: Boolean = true)

@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties(AuthProperties::class)
class AccessTokenConfig(properties: AuthProperties) {

    private val key: SecretKey = signingKeyOf(properties)

    @Bean
    fun accessTokenEncoder(): JwtEncoder = NimbusJwtEncoder.withSecretKey(key).algorithm(MacAlgorithm.HS256).build()

    @Bean
    fun accessTokenDecoder(sessionRepository: SessionRepository): JwtDecoder =
        NimbusJwtDecoder.withSecretKey(key).macAlgorithm(MacAlgorithm.HS256).build()
            .apply { setJwtValidator(ActiveSessionValidator(sessionRepository)) }

    private fun signingKeyOf(properties: AuthProperties): SecretKey {
        val bytes = properties.signingKey.toByteArray()
        check(bytes.size >= MIN_KEY_BYTES) {
            "The key that signs the access tokens needs at least $MIN_KEY_BYTES bytes. " +
                "Set MENULABS_AUTH_SIGNING_KEY, for example with the output of: openssl rand -base64 48"
        }
        return SecretKeySpec(bytes, "HmacSHA256")
    }
}

@Component
class AccessTokens(private val encoder: JwtEncoder) {

    fun issueAccessToken(session: Session, now: Instant): String {
        val claims = JwtClaimsSet.builder()
            .subject(session.userId.value.toString())
            .issuedAt(now)
            .expiresAt(now + ACCESS_TOKEN_LIFETIME)
            .claim(SESSION_CLAIM, session.id.toString())
            .claim(AUTHENTICATED_AT_CLAIM, session.authenticatedAt.epochSecond)
            .build()
        return encoder.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims)).tokenValue
    }
}

internal val Jwt.userId: UserId get() = UserId(UUID.fromString(subject))

internal val Jwt.sessionId: UUID get() = UUID.fromString(getClaimAsString(SESSION_CLAIM))

internal val Jwt.authenticatedAt: Instant get() = checkNotNull(getClaimAsInstant(AUTHENTICATED_AT_CLAIM))

private class ActiveSessionValidator(private val sessionRepository: SessionRepository) : OAuth2TokenValidator<Jwt> {

    private val timestamps = JwtTimestampValidator(Duration.ZERO)

    override fun validate(token: Jwt): OAuth2TokenValidatorResult {
        val result = timestamps.validate(token)
        return when {
            result.hasErrors() -> result
            sessionRepository.existsActiveSession(token.sessionId, token.userId, Instant.now()) -> result
            else -> OAuth2TokenValidatorResult.failure(OAuth2Error(OAuth2ErrorCodes.INVALID_TOKEN))
        }
    }
}
