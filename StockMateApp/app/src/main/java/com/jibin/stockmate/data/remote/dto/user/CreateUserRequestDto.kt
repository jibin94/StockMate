package com.jibin.stockmate.data.remote.dto.user

import kotlinx.serialization.Serializable

@Serializable
data class CreateUserRequestDto(
	val name: String,
	val email: String,
	val password: String
)
