package com.jibin.stockmate.dto.auth

data class UserResponse(
	val id: String,
	val name: String,
	val email: String,
	val role: String,
	val status: String
)
