package com.jibin.stockmate.data.remote.dto.category

import kotlinx.serialization.Serializable

// Same shape for create and update — mirrors the backend's single CategoryRequest DTO (§6.3).
@Serializable
data class CategoryRequestDto(
	val name: String,
	val description: String? = null
)
