package com.jibin.stockmate.dto.auth

data class LoginResponse(
	val token: String,
	val expiresIn: Long,
	val user: UserResponse
)
