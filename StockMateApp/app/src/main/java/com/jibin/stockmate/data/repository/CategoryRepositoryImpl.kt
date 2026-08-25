package com.jibin.stockmate.data.repository

import com.jibin.stockmate.data.remote.api.CategoryApi
import com.jibin.stockmate.data.remote.dto.ApiEnvelopeDto
import com.jibin.stockmate.data.remote.dto.category.CategoryRequestDto
import com.jibin.stockmate.data.remote.dto.category.CategoryResponseDto
import com.jibin.stockmate.domain.model.Category
import com.jibin.stockmate.domain.repository.CategoryRepository
import com.jibin.stockmate.utils.ApiError
import com.jibin.stockmate.utils.ApiResult
import com.jibin.stockmate.utils.safeApiCall
import kotlinx.serialization.json.Json
import javax.inject.Inject

class CategoryRepositoryImpl @Inject constructor(
	private val categoryApi: CategoryApi,
	private val json: Json
) : CategoryRepository {

	override suspend fun listCategories(): ApiResult<List<Category>> {
		val result = safeApiCall(json) { categoryApi.listCategories() }
		return when (result) {
			is ApiResult.Success -> ApiResult.Success(result.data.data.map { it.toDomain() })
			is ApiResult.Error -> result
		}
	}

	override suspend fun createCategory(name: String, description: String?): ApiResult<Category> =
		mapSingle(safeApiCall(json) { categoryApi.createCategory(CategoryRequestDto(name, description)) })

	override suspend fun updateCategory(id: String, name: String, description: String?): ApiResult<Category> =
		mapSingle(safeApiCall(json) { categoryApi.updateCategory(id, CategoryRequestDto(name, description)) })

	override suspend fun deleteCategory(id: String): ApiResult<Unit> =
		when (val result = safeApiCall(json) { categoryApi.deleteCategory(id) }) {
			is ApiResult.Success -> ApiResult.Success(Unit)
			is ApiResult.Error -> result
		}

	private fun mapSingle(result: ApiResult<ApiEnvelopeDto<CategoryResponseDto>>): ApiResult<Category> =
		when (result) {
			is ApiResult.Success -> {
				val body = result.data.data
				if (body == null) ApiResult.Error(ApiError.Unknown) else ApiResult.Success(body.toDomain())
			}
			is ApiResult.Error -> result
		}
}

private fun CategoryResponseDto.toDomain() = Category(id = id, name = name, description = description)
