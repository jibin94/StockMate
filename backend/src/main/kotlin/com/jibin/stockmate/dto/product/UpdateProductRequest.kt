package com.jibin.stockmate.dto.product

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Positive
import jakarta.validation.constraints.PositiveOrZero

// Deliberately has no `quantity` field — stock level only ever changes through StockService
// (§6.2 "PUT /api/products/{id}" note in docs/PROJECT_ARCHITECTURE.md), so there is nothing here
// for a caller to (mis)use to bypass the stock-transaction audit trail.
data class UpdateProductRequest(
	@field:NotBlank(message = "Product name is required.")
	val name: String,
	@field:NotBlank(message = "SKU is required.")
	val sku: String,
	@field:NotBlank(message = "Category is required.")
	val categoryId: String,
	@field:Positive(message = "Enter a selling price greater than 0.")
	val price: Double,
	@field:PositiveOrZero(message = "Minimum stock cannot be negative.")
	val minimumStock: Int = 0,
	val description: String? = null,
	val imageUrl: String? = null
)
