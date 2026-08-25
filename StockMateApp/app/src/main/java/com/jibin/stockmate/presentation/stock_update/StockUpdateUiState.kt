package com.jibin.stockmate.presentation.stock_update

import com.jibin.stockmate.domain.model.Product
import com.jibin.stockmate.domain.model.StockReason
import com.jibin.stockmate.domain.model.TransactionType

data class StockUpdateUiState(
	val isLoading: Boolean = true,
	val productOptions: List<Product> = emptyList(),
	val selectedProductId: String? = null,
	val productName: String = "",
	val currentStock: Int = 0,
	val type: TransactionType = TransactionType.STOCK_IN,
	val quantity: String = "",
	val reason: StockReason = StockReason.PURCHASE,
	val notes: String = "",
	val isSaving: Boolean = false,
	val errorMessage: String? = null,
	val loadErrorMessage: String? = null
) {
	// Live preview of stock level after this transaction, shown next to "Current" in the UI.
	// Can go negative for a stock-out larger than currentStock; the screen renders that as "—".
	val afterStock: Int
		get() {
			val qty = quantity.toIntOrNull() ?: 0
			return if (type == TransactionType.STOCK_IN) currentStock + qty else currentStock - qty
		}
}
