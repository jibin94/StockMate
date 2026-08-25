package com.jibin.stockmate.security

import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.stereotype.Component
import org.springframework.web.filter.OncePerRequestFilter

@Component
class JwtAuthenticationFilter(
	private val jwtService: JwtService,
	private val userDetailsService: CustomUserDetailsService
) : OncePerRequestFilter() {

	override fun doFilterInternal(
		request: HttpServletRequest,
		response: HttpServletResponse,
		filterChain: FilterChain
	) {
		val header = request.getHeader("Authorization")
		if (header != null && header.startsWith("Bearer ")) {
			val token = header.removePrefix("Bearer ").trim()
			try {
				val jwt = jwtService.parse(token)
				if (SecurityContextHolder.getContext().authentication == null) {
					// Re-loaded from the database on every request (not cached from login), so a
					// disabled account's existing token stops working on its very next request
					// rather than only at its next login (docs/ROLE_MANAGEMENT_ANALYSIS.md
					// decision #2) — but loadUserByUsername alone doesn't enforce isEnabled(), so
					// that check has to happen explicitly here.
					val userDetails = userDetailsService.loadUserByUsername(jwt.email)
					if (userDetails.isEnabled) {
						val authentication = UsernamePasswordAuthenticationToken(userDetails, null, userDetails.authorities)
						SecurityContextHolder.getContext().authentication = authentication
					}
				}
			} catch (ex: Exception) {
				// Invalid/expired/malformed token: leave the context empty rather than throwing —
				// the request falls through as unauthenticated and SecurityConfig's entry point
				// turns that into a 401 UNAUTHORIZED envelope.
				SecurityContextHolder.clearContext()
			}
		}
		filterChain.doFilter(request, response)
	}
}
