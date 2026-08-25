package com.jibin.stockmate.domain.model

data class Dashboard(
	val totalProducts: Int,
	val totalStock: Int,
	val lowStockCount: Int,
	val todayChangeCount: Int,
	val totalStaff: Int,
	val lowStockProducts: List<Product>,
	val recentTransactions: List<StockTransaction>
)
