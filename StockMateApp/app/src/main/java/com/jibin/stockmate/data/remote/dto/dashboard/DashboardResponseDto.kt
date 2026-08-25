package com.jibin.stockmate.data.remote.dto.dashboard

import com.jibin.stockmate.data.remote.dto.product.ProductResponseDto
import com.jibin.stockmate.data.remote.dto.stock.StockTransactionResponseDto
import kotlinx.serialization.Serializable

// Mirrors §6.5 of docs/PROJECT_ARCHITECTURE.md.
@Serializable
data class DashboardResponseDto(
	val totalProducts: Int,
	val totalStock: Int,
	val lowStockCount: Int,
	val todayChangeCount: Int,
	val totalStaff: Int,
	val lowStockProducts: List<ProductResponseDto>,
	val recentTransactions: List<StockTransactionResponseDto>
)
