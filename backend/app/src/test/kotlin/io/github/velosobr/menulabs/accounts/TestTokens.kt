package io.github.velosobr.menulabs.accounts

import io.github.velosobr.menulabs.SIGNING_KEY
import org.springframework.security.oauth2.jose.jws.MacAlgorithm
import org.springframework.security.oauth2.jwt.JwsHeader
import org.springframework.security.oauth2.jwt.JwtClaimsSet
import org.springframework.security.oauth2.jwt.JwtEncoderParameters
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder
import tools.jackson.databind.JsonNode
import tools.jackson.databind.json.JsonMapper
import java.time.Instant
import java.util.Base64
import javax.crypto.spec.SecretKeySpec

internal fun claimsOf(accessToken: String): JsonNode =
    JsonMapper.shared().readTree(Base64.getUrlDecoder().decode(accessToken.split(".")[1]))

internal fun sign(claims: JsonNode, expiresAt: Instant, key: String = SIGNING_KEY): String {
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
