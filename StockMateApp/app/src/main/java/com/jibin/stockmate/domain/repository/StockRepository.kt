package com.jibin.stockmate.domain.repository

import com.jibin.stockmate.domain.model.PagedResult
import com.jibin.stockmate.domain.model.StockTransaction
import com.jibin.stockmate.domain.model.StockTransactionInput
import com.jibin.stockmate.domain.model.TransactionType
import com.jibin.stockmate.utils.ApiResult

interface StockRepository {
	suspend fun recordTransaction(input: StockTransactionInput): ApiResult<StockTransaction>

	suspend fun listTransactions(
		productId: String? = null,
		type: TransactionType? = null,
		search: String? = null,
		page: Int = 0,
		size: Int = 20
	): ApiResult<PagedResult<StockTransaction>>
}
