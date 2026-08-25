package com.jibin.stockmate.security

import com.jibin.stockmate.domain.Role
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class JwtServiceTest {

	private val jwtService = JwtService(JwtProperties(secret = "test-secret-test-secret-test-32b", expirationSeconds = 3600))

	@Test
	fun `generated token round-trips through parse`() {
		val token = jwtService.generateToken("user-1", "ravi@sharmastores.in", Role.ADMIN)
		val parsed = jwtService.parse(token)

		assertEquals("user-1", parsed.userId)
		assertEquals("ravi@sharmastores.in", parsed.email)
		assertEquals(Role.ADMIN, parsed.role)
	}
}
