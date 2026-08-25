package com.jibin.stockmate.dto.product

import java.time.Instant

data class ProductResponse(
	val id: String,
	val name: String,
	val sku: String,
	val categoryId: String,
	val categoryName: String,
	val price: Double,
	val quantity: Int,
	val minimumStock: Int,
	val description: String?,
	val imageUrl: String?,
	val status: String,
	val createdAt: Instant?,
	val updatedAt: Instant?
)
