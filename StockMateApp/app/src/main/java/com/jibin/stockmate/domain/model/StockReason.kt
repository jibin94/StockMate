package com.jibin.stockmate.domain.model

// One shared enum mirroring the backend (§7.4 of docs/PROJECT_ARCHITECTURE.md); the server
// validates the reason is legal for the submitted type, the UI just narrows the dropdown options.
enum class StockReason { PURCHASE, RETURN_FROM_CUSTOMER, STOCK_CORRECTION, SALE, DAMAGED, EXPIRED }

fun reasonsFor(type: TransactionType): List<StockReason> = when (type) {
	TransactionType.STOCK_IN -> listOf(StockReason.PURCHASE, StockReason.RETURN_FROM_CUSTOMER, StockReason.STOCK_CORRECTION)
	TransactionType.STOCK_OUT -> listOf(StockReason.SALE, StockReason.DAMAGED, StockReason.EXPIRED, StockReason.STOCK_CORRECTION)
}

fun defaultReasonFor(type: TransactionType): StockReason = reasonsFor(type).first()
