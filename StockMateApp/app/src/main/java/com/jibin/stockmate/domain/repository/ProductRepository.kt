package com.jibin.stockmate.domain.repository

import com.jibin.stockmate.domain.model.PagedResult
import com.jibin.stockmate.domain.model.Product
import com.jibin.stockmate.domain.model.ProductInput
import com.jibin.stockmate.domain.model.ProductStatus
import com.jibin.stockmate.utils.ApiResult

interface ProductRepository {
	suspend fun listProducts(
		search: String? = null,
		categoryId: String? = null,
		status: ProductStatus? = null,
		page: Int = 0,
		size: Int = 20
	): ApiResult<PagedResult<Product>>

	suspend fun getProduct(id: String): ApiResult<Product>

	suspend fun createProduct(input: ProductInput): ApiResult<Product>

	suspend fun updateProduct(id: String, input: ProductInput): ApiResult<Product>

	suspend fun deleteProduct(id: String): ApiResult<Unit>
}
