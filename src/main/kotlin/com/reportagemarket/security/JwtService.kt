package com.reportagemarket.security

import io.jsonwebtoken.Claims
import io.jsonwebtoken.Jwts
import io.jsonwebtoken.io.Decoders
import io.jsonwebtoken.security.Keys
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import java.security.Key
import java.util.Date

@Service
class JwtService(
    @Value("\${app.security.jwt.secret}") private val secretBase64: String,
    @Value("\${app.security.jwt.expiration-ms}") private val expirationMs: Long,
) {

    private val signingKey: Key by lazy {
        Keys.hmacShaKeyFor(Decoders.BASE64.decode(secretBase64))
    }

    fun generateToken(subject: String, claims: Map<String, Any> = emptyMap()): String {
        val now = Date()
        val expiry = Date(now.time + expirationMs)
        return Jwts.builder()
            .claims(claims)
            .subject(subject)
            .issuedAt(now)
            .expiration(expiry)
            .signWith(signingKey)
            .compact()
    }

    fun extractUsername(token: String): String = parseClaims(token).subject

    fun isValid(token: String, expectedSubject: String): Boolean = try {
        val claims = parseClaims(token)
        claims.subject == expectedSubject && claims.expiration.after(Date())
    } catch (_: Exception) {
        false
    }

    private fun parseClaims(token: String): Claims =
        Jwts.parser()
            .verifyWith(signingKey as javax.crypto.SecretKey)
            .build()
            .parseSignedClaims(token)
            .payload
}
