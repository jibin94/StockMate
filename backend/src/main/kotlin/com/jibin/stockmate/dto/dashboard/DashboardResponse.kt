package com.jibin.stockmate.dto.dashboard

import com.jibin.stockmate.dto.product.ProductResponse
import com.jibin.stockmate.dto.stock.StockTransactionResponse

data class DashboardResponse(
	val totalProducts: Int,
	val totalStock: Int,
	val lowStockCount: Int,
	val todayChangeCount: Int,
	val totalStaff: Int,
	val lowStockProducts: List<ProductResponse>,
	val recentTransactions: List<StockTransactionResponse>
)
