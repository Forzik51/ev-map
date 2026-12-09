package com.evmap.serverapp.features.auth.application

import com.evmap.serverapp.features.auth.infra.AuthUser
import org.springframework.beans.factory.annotation.Value
import org.springframework.security.oauth2.jwt.JwtClaimsSet
import org.springframework.security.oauth2.jwt.JwtEncoder
import org.springframework.security.oauth2.jwt.JwtEncoderParameters
import org.springframework.security.oauth2.jwt.JwsHeader
import org.springframework.security.oauth2.jose.jws.MacAlgorithm
import org.springframework.stereotype.Service
import java.time.Duration
import java.time.Instant

/** Wystawia podpisany token dostępu z tożsamością, rolą oraz wersją uwierzytelnienia. */
@Service
class JwtTokenService(
    private val jwtEncoder: JwtEncoder,
    @Value("\${app.security.jwt.issuer:evmap}") private val issuer: String,
    @Value("\${app.security.jwt.access-token-minutes:15}") private val accessTokenMinutes: Long,
) {
    val accessTokenTtl: Duration = Duration.ofMinutes(accessTokenMinutes)

    /** Podpisuje token dostępu dla podanego konta z określonym terminem ważności. */
    fun createAccessToken(user: AuthUser): String {
        val now = Instant.now()
        val claims = JwtClaimsSet.builder()
            .issuer(issuer)
            .issuedAt(now)
            .expiresAt(now.plus(accessTokenTtl))
            .subject(user.id.toString())
            .claim("userId", user.id)
            .claim("username", user.username)
            .claim("role", user.role)
            .claim("authVersion", user.authVersion)
            .build()
        val headers = JwsHeader.with(MacAlgorithm.HS256).build()

        return jwtEncoder.encode(JwtEncoderParameters.from(headers, claims)).tokenValue
    }
}
