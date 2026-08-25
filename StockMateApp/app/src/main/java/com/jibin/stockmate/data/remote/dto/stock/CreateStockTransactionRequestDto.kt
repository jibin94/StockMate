package com.jibin.stockmate.data.remote.dto.stock

import kotlinx.serialization.Serializable

@Serializable
data class CreateStockTransactionRequestDto(
	val productId: String,
	val type: String,
	val quantity: Int,
	val reason: String,
	val notes: String? = null
)
