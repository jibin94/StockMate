package com.jibin.stockmate.data.remote.dto.product

import kotlinx.serialization.Serializable

// No `quantity` — matches the backend's UpdateProductRequest (§6.2 of docs/PROJECT_ARCHITECTURE.md):
// stock level only ever changes through the stock endpoint, never through product edits.
@Serializable
data class UpdateProductRequestDto(
	val name: String,
	val sku: String,
	val categoryId: String,
	val price: Double,
	val minimumStock: Int = 0,
	val description: String? = null,
	val imageUrl: String? = null
)
