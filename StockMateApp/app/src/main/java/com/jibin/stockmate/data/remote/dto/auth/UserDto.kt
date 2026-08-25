package com.jibin.stockmate.data.remote.dto.auth

import kotlinx.serialization.Serializable

@Serializable
data class UserDto(
	val id: String,
	val name: String,
	val email: String,
	val role: String,
	val status: String
)
