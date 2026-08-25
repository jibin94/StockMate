package com.jibin.stockmate.data.remote.dto.product

import kotlinx.serialization.Serializable

// Mirrors ProductResponse from §11 of docs/PROJECT_ARCHITECTURE.md. createdAt/updatedAt are kept
// as raw strings — the Products list/detail UI doesn't need to parse them into real timestamps yet.
@Serializable
data class ProductResponseDto(
	val id: String,
	val name: String,
	val sku: String,
	val categoryId: String,
	val categoryName: String,
	val price: Double,
	val quantity: Int,
	val minimumStock: Int,
	val description: String? = null,
	val imageUrl: String? = null,
	val status: String,
	val createdAt: String? = null,
	val updatedAt: String? = null
)
