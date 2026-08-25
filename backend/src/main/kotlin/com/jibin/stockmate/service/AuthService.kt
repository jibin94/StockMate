package com.jibin.stockmate.service

import com.jibin.stockmate.domain.User
import com.jibin.stockmate.dto.auth.LoginRequest
import com.jibin.stockmate.dto.auth.LoginResponse
import com.jibin.stockmate.dto.auth.UserResponse
import com.jibin.stockmate.security.JwtProperties
import com.jibin.stockmate.security.JwtService
import com.jibin.stockmate.security.SecurityUser
import org.springframework.security.authentication.AuthenticationManager
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.stereotype.Service

@Service
class AuthService(
	private val authenticationManager: AuthenticationManager,
	private val jwtService: JwtService,
	private val jwtProperties: JwtProperties
) {
	// Any bad-credentials / unknown-email failure surfaces as AuthenticationException, which
	// GlobalExceptionHandler maps to a single generic 401 message — this deliberately doesn't
	// distinguish "wrong password" from "no such account" so login can't be used to enumerate emails.
	fun login(request: LoginRequest): LoginResponse {
		val authentication = authenticationManager.authenticate(
			UsernamePasswordAuthenticationToken(request.email, request.password)
		)
		val user = (authentication.principal as SecurityUser).user
		val token = jwtService.generateToken(user.id!!, user.email, user.role)
		return LoginResponse(
			token = token,
			expiresIn = jwtProperties.expirationSeconds,
			user = user.toResponse()
		)
	}
}

fun User.toResponse() = UserResponse(id = id!!, name = name, email = email, role = role.name, status = status.name)
