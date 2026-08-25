package com.jibin.stockmate.data.remote.dto.product

import kotlinx.serialization.Serializable

@Serializable
data class CreateProductRequestDto(
	val name: String,
	val sku: String,
	val categoryId: String,
	val price: Double,
	val quantity: Int = 0,
	val minimumStock: Int = 0,
	val description: String? = null,
	val imageUrl: String? = null
)
