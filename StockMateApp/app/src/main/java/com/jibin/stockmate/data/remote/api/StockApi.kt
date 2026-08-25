package com.jibin.stockmate.data.remote.api

import com.jibin.stockmate.data.remote.dto.ApiEnvelopeDto
import com.jibin.stockmate.data.remote.dto.PagedEnvelopeDto
import com.jibin.stockmate.data.remote.dto.stock.CreateStockTransactionRequestDto
import com.jibin.stockmate.data.remote.dto.stock.StockTransactionResponseDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

// Mirrors §6.4 of docs/PROJECT_ARCHITECTURE.md.
interface StockApi {
	@POST("api/stock")
	suspend fun recordTransaction(@Body request: CreateStockTransactionRequestDto): ApiEnvelopeDto<StockTransactionResponseDto>

	@GET("api/stock/transactions")
	suspend fun listTransactions(
		@Query("productId") productId: String? = null,
		@Query("type") type: String? = null,
		@Query("search") search: String? = null,
		@Query("page") page: Int = 0,
		@Query("size") size: Int = 20
	): PagedEnvelopeDto<StockTransactionResponseDto>
}
