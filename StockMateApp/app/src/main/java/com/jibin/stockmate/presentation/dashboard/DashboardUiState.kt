package com.jibin.stockmate.presentation.dashboard

import com.jibin.stockmate.domain.model.Product
import com.jibin.stockmate.domain.model.StockTransaction

data class DashboardUiState(
	val isLoading: Boolean = true,
	val userName: String = "",
	val isAdmin: Boolean = false,
	val totalProducts: Int = 0,
	val totalStock: Int = 0,
	val lowStockCount: Int = 0,
	val todayChangeCount: Int = 0,
	val totalStaff: Int = 0,
	val lowStockProducts: List<Product> = emptyList(),
	val recentTransactions: List<StockTransaction> = emptyList(),
	val errorMessage: String? = null
)
