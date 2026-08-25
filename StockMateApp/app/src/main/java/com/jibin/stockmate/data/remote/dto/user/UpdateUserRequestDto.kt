package com.jibin.stockmate.data.remote.dto.user

import kotlinx.serialization.Serializable

@Serializable
data class UpdateUserRequestDto(
	val name: String,
	val email: String,
	val newPassword: String? = null
)
