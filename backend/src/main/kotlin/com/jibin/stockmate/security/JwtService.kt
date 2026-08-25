package com.jibin.stockmate.security

import com.jibin.stockmate.domain.Role
import io.jsonwebtoken.Jwts
import io.jsonwebtoken.security.Keys
import org.springframework.stereotype.Component
import java.time.Instant
import java.util.Date
import javax.crypto.SecretKey

data class ParsedJwt(val userId: String, val email: String, val role: Role)

@Component
class JwtService(private val jwtProperties: JwtProperties) {

	// jjwt requires a >=256-bit key for HS256. copyOf pads/truncates to exactly 32 bytes so the
	// dev-default secret in application.yml never blows up with a "key too short" error — any real
	// deployment should still set JWT_SECRET to a properly random 32+ byte value via env var.
	private val signingKey: SecretKey by lazy {
		Keys.hmacShaKeyFor(jwtProperties.secret.toByteArray().copyOf(32))
	}

	fun generateToken(userId: String, email: String, role: Role): String {
		val now = Instant.now()
		val expiry = now.plusSeconds(jwtProperties.expirationSeconds)
		return Jwts.builder()
			.subject(userId)
			.claim("email", email)
			.claim("role", role.name)
			.issuedAt(Date.from(now))
			.expiration(Date.from(expiry))
			.signWith(signingKey)
			.compact()
	}

	// Throws io.jsonwebtoken.JwtException (expired/malformed/bad signature) on any invalid token —
	// callers (JwtAuthenticationFilter) treat that as "not authenticated," not as a hard error.
	fun parse(token: String): ParsedJwt {
		val claims = Jwts.parser()
			.verifyWith(signingKey)
			.build()
			.parseSignedClaims(token)
			.payload
		return ParsedJwt(
			userId = claims.subject,
			email = claims["email"] as String,
			role = Role.valueOf(claims["role"] as String)
		)
	}
}
