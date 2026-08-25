package com.jibin.stockmate.domain.model

// Shared by both create and update — the repository maps this onto CreateProductRequestDto or
// UpdateProductRequestDto as appropriate; `quantity` is simply ignored on update.
data class ProductInput(
	val name: String,
	val sku: String,
	val categoryId: String,
	val price: Double,
	val quantity: Int = 0,
	val minimumStock: Int = 0,
	val description: String? = null,
	val imageUrl: String? = null
)
