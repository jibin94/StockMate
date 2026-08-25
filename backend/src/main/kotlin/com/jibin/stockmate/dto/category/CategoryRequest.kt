package com.jibin.stockmate.dto.category

import jakarta.validation.constraints.NotBlank

data class CategoryRequest(
	@field:NotBlank(message = "Category name is required.")
	val name: String,
	val description: String? = null
)
