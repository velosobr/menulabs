package io.github.velosobr.menulabs.accounts

import io.github.velosobr.menulabs.SIGNING_KEY
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.security.oauth2.jose.jws.MacAlgorithm
import org.springframework.security.oauth2.jwt.JwsHeader
import org.springframework.security.oauth2.jwt.JwtClaimsSet
import org.springframework.security.oauth2.jwt.JwtEncoderParameters
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder
import tools.jackson.databind.JsonNode
import java.time.Instant
import java.util.Base64
import java.util.UUID
import javax.crypto.spec.SecretKeySpec

class AccessTokenTest : AccountsTest() {

    @Autowired
    private lateinit var jdbcClient: JdbcClient

    @Test
    fun `the token has no personal data`() {
        assertEquals(setOf("sub", "sid", "iat", "exp", "auth_time"), claimsOf(openSession().accessToken).propertyNames().toSet())
    }

    @Test
    fun `a request without a token is refused`() {
        assertUnauthorized(accessToken = null)
    }

    @Test
    fun `an expired token is refused`() {
        val claims = claimsOf(openSession().accessToken)

        getAccount(sign(claims, expiresAt = Instant.now().plusSeconds(60))).expectStatus().isOk
        assertUnauthorized(sign(claims, expiresAt = Instant.now().minusSeconds(1)))
    }

    @Test
    fun `a token signed with another key is refused`() {
        val claims = claimsOf(openSession().accessToken)

        assertUnauthorized(sign(claims, expiresAt = Instant.now().plusSeconds(60), key = "${UUID.randomUUID()}"))
    }

    @Test
    fun `a token without a signature is refused`() {
        val (_, claims, signature) = openSession().accessToken.split(".")
        val header = Base64.getUrlEncoder().withoutPadding().encodeToString("""{"alg":"none"}""".toByteArray())

        assertUnauthorized("$header.$claims.")
        assertUnauthorized("$header.$claims.$signature")
    }

    @Test
    fun `a token with changed claims is refused`() {
        val (header, _, signature) = openSession().accessToken.split(".")
        val otherClaims = register(email = "other-$email").json(expectedStatus = 201).accessToken.split(".")[1]

        assertUnauthorized("$header.$otherClaims.$signature")
    }

    @Test
    fun `the token of a session that ended is refused`() {
        val session = openSession()
        val other = signIn().json(expectedStatus = 200)

        jdbcClient.sql("DELETE FROM accounts.sessions WHERE id = ?").param(UUID.fromString(claimsOf(session.accessToken)["sid"].asString())).update()

        assertUnauthorized(session.accessToken)
        getAccount(other.accessToken).expectStatus().isOk
    }

    @Test
    fun `a short key is refused without showing it`() {
        val failure = assertThrows(IllegalStateException::class.java) { AccessTokenConfig(AuthProperties(signingKey = "short-key")) }

        assertTrue(failure.message.orEmpty().contains("MENULABS_AUTH_SIGNING_KEY"))
        assertTrue(!failure.message.orEmpty().contains("short-key"))
    }

    private fun assertUnauthorized(accessToken: String?) {
        val problem = getAccount(accessToken).json(expectedStatus = 401)

        assertEquals(parse("""{"status":401,"title":"Unauthorized","code":"UNAUTHORIZED"}"""), problem)
    }

    private fun claimsOf(accessToken: String): JsonNode = parse(String(Base64.getUrlDecoder().decode(accessToken.split(".")[1])))

    private fun sign(claims: JsonNode, expiresAt: Instant, key: String = SIGNING_KEY): String {
        val encoder = NimbusJwtEncoder.withSecretKey(SecretKeySpec(key.toByteArray(), "HmacSHA256")).algorithm(MacAlgorithm.HS256).build()
        val changed = JwtClaimsSet.builder()
            .subject(claims["sub"].asString())
            .claim("sid", claims["sid"].asString())
            .claim("auth_time", claims["auth_time"].asLong())
            .issuedAt(expiresAt.minusSeconds(900))
            .expiresAt(expiresAt)
            .build()
        return encoder.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), changed)).tokenValue
    }
}
