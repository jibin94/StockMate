package com.jibin.stockmate.data.repository

import com.jibin.stockmate.data.remote.api.DashboardApi
import com.jibin.stockmate.data.remote.dto.dashboard.DashboardResponseDto
import com.jibin.stockmate.data.remote.dto.product.ProductResponseDto
import com.jibin.stockmate.data.remote.dto.stock.StockTransactionResponseDto
import com.jibin.stockmate.domain.model.Dashboard
import com.jibin.stockmate.domain.model.Product
import com.jibin.stockmate.domain.model.ProductStatus
import com.jibin.stockmate.domain.model.StockReason
import com.jibin.stockmate.domain.model.StockTransaction
import com.jibin.stockmate.domain.model.TransactionType
import com.jibin.stockmate.domain.repository.DashboardRepository
import com.jibin.stockmate.utils.ApiError
import com.jibin.stockmate.utils.ApiResult
import com.jibin.stockmate.utils.safeApiCall
import kotlinx.serialization.json.Json
import javax.inject.Inject

class DashboardRepositoryImpl @Inject constructor(
	private val dashboardApi: DashboardApi,
	private val json: Json
) : DashboardRepository {

	override suspend fun getDashboard(): ApiResult<Dashboard> {
		val result = safeApiCall(json) { dashboardApi.getDashboard() }
		return when (result) {
			is ApiResult.Success -> {
				val body: DashboardResponseDto? = result.data.data
				if (body == null) ApiResult.Error(ApiError.Unknown) else ApiResult.Success(body.toDomain())
			}
			is ApiResult.Error -> result
		}
	}
}

private fun DashboardResponseDto.toDomain() = Dashboard(
	totalProducts = totalProducts,
	totalStock = totalStock,
	lowStockCount = lowStockCount,
	todayChangeCount = todayChangeCount,
	totalStaff = totalStaff,
	lowStockProducts = lowStockProducts.map { it.toDomain() },
	recentTransactions = recentTransactions.map { it.toDomain() }
)

private fun ProductResponseDto.toDomain() = Product(
	id = id,
	name = name,
	sku = sku,
	categoryId = categoryId,
	categoryName = categoryName,
	price = price,
	quantity = quantity,
	minimumStock = minimumStock,
	description = description,
	imageUrl = imageUrl,
	status = ProductStatus.valueOf(status)
)

private fun StockTransactionResponseDto.toDomain() = StockTransaction(
	id = id,
	productId = productId,
	productName = productName,
	type = TransactionType.valueOf(type),
	quantity = quantity,
	previousStock = previousStock,
	newStock = newStock,
	reason = StockReason.valueOf(reason),
	notes = notes,
	createdAt = createdAt,
	createdByName = createdByName
)
