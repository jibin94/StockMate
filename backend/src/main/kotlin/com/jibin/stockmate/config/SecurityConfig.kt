package com.jibin.stockmate.config

import com.fasterxml.jackson.databind.ObjectMapper
import com.jibin.stockmate.exception.ErrorCode
import com.jibin.stockmate.security.CustomUserDetailsService
import com.jibin.stockmate.security.JwtAuthenticationFilter
import com.jibin.stockmate.web.ApiResponse
import jakarta.servlet.http.HttpServletResponse
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.security.authentication.AuthenticationManager
import org.springframework.security.authentication.ProviderManager
import org.springframework.security.authentication.dao.DaoAuthenticationProvider
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity
import org.springframework.security.config.http.SessionCreationPolicy
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.security.web.SecurityFilterChain
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter
import org.springframework.web.cors.CorsConfiguration
import org.springframework.web.cors.CorsConfigurationSource
import org.springframework.web.cors.UrlBasedCorsConfigurationSource

// @EnableMethodSecurity backs the @PreAuthorize("hasRole('ADMIN')") checks on the admin-only
// endpoints (user management, product/category delete — §9.3 of docs/PROJECT_ARCHITECTURE.md) —
// everything else in v1 only requires "authenticated", enforced below via anyRequest().authenticated().
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
class SecurityConfig(
	private val userDetailsService: CustomUserDetailsService,
	private val jwtAuthenticationFilter: JwtAuthenticationFilter,
	private val objectMapper: ObjectMapper
) {

	@Bean
	fun passwordEncoder(): PasswordEncoder = BCryptPasswordEncoder()

	@Bean
	fun authenticationProvider(): DaoAuthenticationProvider {
		val provider = DaoAuthenticationProvider(userDetailsService)
		provider.setPasswordEncoder(passwordEncoder())
		return provider
	}

	@Bean
	fun authenticationManager(): AuthenticationManager = ProviderManager(authenticationProvider())

	@Bean
	fun securityFilterChain(http: HttpSecurity): SecurityFilterChain {
		http
			.csrf { it.disable() }
			.cors { it.configurationSource(corsConfigurationSource()) }
			.sessionManagement { it.sessionCreationPolicy(SessionCreationPolicy.STATELESS) }
			.authorizeHttpRequests { auth ->
				auth
					.requestMatchers("/api/auth/login").permitAll()
					.anyRequest().authenticated()
			}
			.exceptionHandling { handling ->
				handling
					.authenticationEntryPoint { _, response, _ ->
						writeError(response, HttpStatus.UNAUTHORIZED, ErrorCode.UNAUTHORIZED, "Authentication required.")
					}
					.accessDeniedHandler { _, response, _ ->
						writeError(response, HttpStatus.FORBIDDEN, ErrorCode.FORBIDDEN, "You don't have permission for this action.")
					}
			}
			.addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter::class.java)
		return http.build()
	}

	private fun writeError(response: HttpServletResponse, status: HttpStatus, errorCode: ErrorCode, message: String) {
		response.status = status.value()
		response.contentType = MediaType.APPLICATION_JSON_VALUE
		response.writer.write(objectMapper.writeValueAsString(ApiResponse.error(message, errorCode.name)))
	}

	// Permissive for local development against the Android app; tighten allowedOriginPatterns
	// before any real deployment (§13 of docs/PROJECT_ARCHITECTURE.md).
	@Bean
	fun corsConfigurationSource(): CorsConfigurationSource {
		val configuration = CorsConfiguration()
		configuration.allowedOriginPatterns = listOf("*")
		configuration.allowedMethods = listOf("GET", "POST", "PUT", "DELETE", "OPTIONS")
		configuration.allowedHeaders = listOf("*")
		val source = UrlBasedCorsConfigurationSource()
		source.registerCorsConfiguration("/**", configuration)
		return source
	}
}
