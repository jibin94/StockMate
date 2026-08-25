package com.jibin.stockmate.dto.category

import java.time.Instant

data class CategoryResponse(
	val id: String,
	val name: String,
	val description: String?,
	val createdAt: Instant?,
	val updatedAt: Instant?
)
