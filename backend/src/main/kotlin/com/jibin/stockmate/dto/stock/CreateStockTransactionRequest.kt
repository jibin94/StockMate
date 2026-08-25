package com.jibin.stockmate.dto.stock

import com.jibin.stockmate.domain.StockReason
import com.jibin.stockmate.domain.TransactionType
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Positive

data class CreateStockTransactionRequest(
	@field:NotBlank(message = "Product is required.")
	val productId: String,
	@field:NotNull(message = "Transaction type is required.")
	val type: TransactionType,
	@field:Positive(message = "Enter a quantity of at least 1.")
	val quantity: Int,
	@field:NotNull(message = "Reason is required.")
	val reason: StockReason,
	val notes: String? = null
)
