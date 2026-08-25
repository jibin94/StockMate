package com.jibin.stockmate.data.remote.dto.category

import kotlinx.serialization.Serializable

@Serializable
data class CategoryResponseDto(
	val id: String,
	val name: String,
	val description: String? = null,
	val createdAt: String? = null,
	val updatedAt: String? = null
)
