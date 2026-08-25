package com.jibin.stockmate.domain.model

data class User(
	val id: String,
	val name: String,
	val email: String,
	val role: UserRole,
	val status: UserStatus
)
