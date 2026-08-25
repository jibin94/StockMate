package com.jibin.stockmate.domain.model

data class Product(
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
	val status: ProductStatus
)
