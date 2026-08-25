package com.jibin.stockmate.data.repository

import com.jibin.stockmate.data.remote.api.ProductApi
import com.jibin.stockmate.data.remote.dto.ApiEnvelopeDto
import com.jibin.stockmate.data.remote.dto.PagedEnvelopeDto
import com.jibin.stockmate.data.remote.dto.product.CreateProductRequestDto
import com.jibin.stockmate.data.remote.dto.product.ProductResponseDto
import com.jibin.stockmate.data.remote.dto.product.UpdateProductRequestDto
import com.jibin.stockmate.domain.model.PagedResult
import com.jibin.stockmate.domain.model.Product
import com.jibin.stockmate.domain.model.ProductInput
import com.jibin.stockmate.domain.model.ProductStatus
import com.jibin.stockmate.domain.repository.ProductRepository
import com.jibin.stockmate.utils.ApiError
import com.jibin.stockmate.utils.ApiResult
import com.jibin.stockmate.utils.safeApiCall
import kotlinx.serialization.json.Json
import javax.inject.Inject

class ProductRepositoryImpl @Inject constructor(
	private val productApi: ProductApi,
	private val json: Json
) : ProductRepository {

	override suspend fun listProducts(
		search: String?,
		categoryId: String?,
		status: ProductStatus?,
		page: Int,
		size: Int
	): ApiResult<PagedResult<Product>> {
		val result = safeApiCall(json) {
			productApi.listProducts(search = search, categoryId = categoryId, status = status?.name, page = page, size = size)
		}
		return when (result) {
			is ApiResult.Success -> ApiResult.Success(result.data.toDomain())
			is ApiResult.Error -> result
		}
	}

	override suspend fun getProduct(id: String): ApiResult<Product> =
		mapSingle(safeApiCall(json) { productApi.getProduct(id) })

	override suspend fun createProduct(input: ProductInput): ApiResult<Product> =
		mapSingle(
			safeApiCall(json) {
				productApi.createProduct(
					CreateProductRequestDto(
						name = input.name,
						sku = input.sku,
						categoryId = input.categoryId,
						price = input.price,
						quantity = input.quantity,
						minimumStock = input.minimumStock,
						description = input.description,
						imageUrl = input.imageUrl
					)
				)
			}
		)

	override suspend fun updateProduct(id: String, input: ProductInput): ApiResult<Product> =
		mapSingle(
			safeApiCall(json) {
				productApi.updateProduct(
					id,
					UpdateProductRequestDto(
						name = input.name,
						sku = input.sku,
						categoryId = input.categoryId,
						price = input.price,
						minimumStock = input.minimumStock,
						description = input.description,
						imageUrl = input.imageUrl
					)
				)
			}
		)

	override suspend fun deleteProduct(id: String): ApiResult<Unit> {
		return when (val result = safeApiCall(json) { productApi.deleteProduct(id) }) {
			is ApiResult.Success -> ApiResult.Success(Unit)
			is ApiResult.Error -> result
		}
	}

	private fun mapSingle(result: ApiResult<ApiEnvelopeDto<ProductResponseDto>>): ApiResult<Product> =
		when (result) {
			is ApiResult.Success -> {
				val body = result.data.data
				if (body == null) ApiResult.Error(ApiError.Unknown) else ApiResult.Success(body.toDomain())
			}
			is ApiResult.Error -> result
		}
}

private fun PagedEnvelopeDto<ProductResponseDto>.toDomain(): PagedResult<Product> = PagedResult(
	items = data.map { it.toDomain() },
	page = page,
	size = size,
	totalElements = totalElements,
	totalPages = totalPages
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
