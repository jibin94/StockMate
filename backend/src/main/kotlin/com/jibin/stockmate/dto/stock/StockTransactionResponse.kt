package com.jibin.stockmate.dto.stock

import java.time.Instant

data class StockTransactionResponse(
	val id: String,
	val productId: String,
	val productName: String,
	val type: String,
	val quantity: Int,
	val previousStock: Int,
	val newStock: Int,
	val reason: String,
	val notes: String?,
	val createdAt: Instant?,
	val createdByName: String
)
