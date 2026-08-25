package com.jibin.stockmate.data.remote.dto.user

import kotlinx.serialization.Serializable

@Serializable
data class UpdateUserStatusRequestDto(
	val status: String
)
