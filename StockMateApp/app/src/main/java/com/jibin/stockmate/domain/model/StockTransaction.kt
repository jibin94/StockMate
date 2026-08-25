package com.jibin.stockmate.domain.model

data class StockTransaction(
	val id: String,
	val productId: String,
	val productName: String,
	val type: TransactionType,
	val quantity: Int,
	val previousStock: Int,
	val newStock: Int,
	val reason: StockReason,
	val notes: String?,
	val createdAt: String?,
	val createdByName: String
)

data class StockTransactionInput(
	val productId: String,
	val type: TransactionType,
	val quantity: Int,
	val reason: StockReason,
	val notes: String? = null
)
