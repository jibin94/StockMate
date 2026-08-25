package com.jibin.stockmate.controller

import com.jibin.stockmate.dto.auth.LoginRequest
import com.jibin.stockmate.dto.auth.LoginResponse
import com.jibin.stockmate.dto.auth.UserResponse
import com.jibin.stockmate.security.SecurityUser
import com.jibin.stockmate.service.AuthService
import com.jibin.stockmate.service.toResponse
import com.jibin.stockmate.web.ApiResponse
import jakarta.validation.Valid
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/auth")
class AuthController(private val authService: AuthService) {

	@PostMapping("/login")
	fun login(@Valid @RequestBody request: LoginRequest): ApiResponse<LoginResponse> =
		ApiResponse.ok(authService.login(request))

	// Stateless JWT: nothing to invalidate server-side in v1 (§6.1 of docs/PROJECT_ARCHITECTURE.md).
	// Kept as a real authenticated endpoint so the Android client always has a single logout call site.
	@PostMapping("/logout")
	fun logout(): ApiResponse<Unit?> = ApiResponse.ok(null)

	@GetMapping("/me")
	fun me(@AuthenticationPrincipal securityUser: SecurityUser): ApiResponse<UserResponse> =
		ApiResponse.ok(securityUser.user.toResponse())
}
