package com.jibin.stockmate.data.remote.dto.user

import kotlinx.serialization.Serializable

@Serializable
data class UserResponseDto(
	val id: String,
	val name: String,
	val email: String,
	val role: String,
	val status: String
)
