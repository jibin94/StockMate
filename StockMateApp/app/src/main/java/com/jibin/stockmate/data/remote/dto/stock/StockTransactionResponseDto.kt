package com.jibin.stockmate.data.remote.dto.stock

import kotlinx.serialization.Serializable

@Serializable
data class StockTransactionResponseDto(
	val id: String,
	val productId: String,
	val productName: String,
	val type: String,
	val quantity: Int,
	val previousStock: Int,
	val newStock: Int,
	val reason: String,
	val notes: String? = null,
	val createdAt: String? = null,
	val createdByName: String
)
