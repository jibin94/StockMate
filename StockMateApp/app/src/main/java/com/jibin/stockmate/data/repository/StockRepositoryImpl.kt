package com.jibin.stockmate.data.repository

import com.jibin.stockmate.data.remote.api.StockApi
import com.jibin.stockmate.data.remote.dto.ApiEnvelopeDto
import com.jibin.stockmate.data.remote.dto.PagedEnvelopeDto
import com.jibin.stockmate.data.remote.dto.stock.CreateStockTransactionRequestDto
import com.jibin.stockmate.data.remote.dto.stock.StockTransactionResponseDto
import com.jibin.stockmate.domain.model.PagedResult
import com.jibin.stockmate.domain.model.StockReason
import com.jibin.stockmate.domain.model.StockTransaction
import com.jibin.stockmate.domain.model.StockTransactionInput
import com.jibin.stockmate.domain.model.TransactionType
import com.jibin.stockmate.domain.repository.StockRepository
import com.jibin.stockmate.utils.ApiError
import com.jibin.stockmate.utils.ApiResult
import com.jibin.stockmate.utils.safeApiCall
import kotlinx.serialization.json.Json
import javax.inject.Inject

class StockRepositoryImpl @Inject constructor(
	private val stockApi: StockApi,
	private val json: Json
) : StockRepository {

	override suspend fun recordTransaction(input: StockTransactionInput): ApiResult<StockTransaction> {
		val result = safeApiCall(json) {
			stockApi.recordTransaction(
				CreateStockTransactionRequestDto(
					productId = input.productId,
					type = input.type.name,
					quantity = input.quantity,
					reason = input.reason.name,
					notes = input.notes
				)
			)
		}
		return mapSingle(result)
	}

	override suspend fun listTransactions(
		productId: String?,
		type: TransactionType?,
		search: String?,
		page: Int,
		size: Int
	): ApiResult<PagedResult<StockTransaction>> {
		val result = safeApiCall(json) {
			stockApi.listTransactions(productId = productId, type = type?.name, search = search, page = page, size = size)
		}
		return when (result) {
			is ApiResult.Success -> ApiResult.Success(result.data.toDomain())
			is ApiResult.Error -> result
		}
	}

	private fun mapSingle(result: ApiResult<ApiEnvelopeDto<StockTransactionResponseDto>>): ApiResult<StockTransaction> =
		when (result) {
			is ApiResult.Success -> {
				val body = result.data.data
				if (body == null) ApiResult.Error(ApiError.Unknown) else ApiResult.Success(body.toDomain())
			}
			is ApiResult.Error -> result
		}
}

private fun PagedEnvelopeDto<StockTransactionResponseDto>.toDomain(): PagedResult<StockTransaction> = PagedResult(
	items = data.map { it.toDomain() },
	page = page,
	size = size,
	totalElements = totalElements,
	totalPages = totalPages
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
