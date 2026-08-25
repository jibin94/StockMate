package com.jibin.stockmate.data.remote.dto.auth

import kotlinx.serialization.Serializable

@Serializable
data class LoginResponseDto(
	val token: String,
	val expiresIn: Long,
	val user: UserDto
)
