package com.jibin.stockmate.service

import com.jibin.stockmate.domain.Role
import com.jibin.stockmate.dto.dashboard.DashboardResponse
import com.jibin.stockmate.repository.ProductRepository
import com.jibin.stockmate.repository.StockTransactionRepository
import com.jibin.stockmate.repository.UserRepository
import org.springframework.data.domain.PageRequest
import org.springframework.stereotype.Service
import java.time.LocalDate
import java.time.ZoneId

@Service
class DashboardService(
	private val productRepository: ProductRepository,
	private val stockTransactionRepository: StockTransactionRepository,
	private val userRepository: UserRepository,
	private val productService: ProductService,
	private val stockService: StockService
) {

	// §6.5 of docs/PROJECT_ARCHITECTURE.md: lowStockProducts is capped to a handful (worst-first),
	// recentTransactions to the last 5 — enough to drive the dashboard without becoming a report.
	// lowStockCount/todayChangeCount are true totals (uncapped) for the dashboard's stat tiles.
	fun summary(): DashboardResponse {
		val allProducts = productRepository.findAll()
		val lowStockProducts = allProducts.filter { it.quantity <= it.minimumStock }
		val lowStock = lowStockProducts
			.sortedBy { it.quantity - it.minimumStock }
			.take(5)
		val recentTransactions = stockTransactionRepository
			.findAllByOrderByCreatedAtDesc(PageRequest.of(0, 5))
			.content
		val startOfToday = LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant()
		val todayChangeCount = stockTransactionRepository.countByCreatedAtGreaterThanEqual(startOfToday)

		return DashboardResponse(
			totalProducts = allProducts.size,
			totalStock = allProducts.sumOf { it.quantity },
			lowStockCount = lowStockProducts.size,
			todayChangeCount = todayChangeCount.toInt(),
			totalStaff = userRepository.countByRole(Role.STAFF).toInt(),
			lowStockProducts = productService.toResponses(lowStock),
			recentTransactions = stockService.toResponses(recentTransactions)
		)
	}
}
