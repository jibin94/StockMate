package com.jibin.stockmate.domain.repository

import com.jibin.stockmate.domain.model.Category
import com.jibin.stockmate.utils.ApiResult

interface CategoryRepository {
	suspend fun listCategories(): ApiResult<List<Category>>

	suspend fun createCategory(name: String, description: String?): ApiResult<Category>

	suspend fun updateCategory(id: String, name: String, description: String?): ApiResult<Category>

	// Rejected with CATEGORY_IN_USE (§6.3 of docs/PROJECT_ARCHITECTURE.md) if any product still
	// references this category — surfaced to the caller as an ApiError.Http like any other error.
	suspend fun deleteCategory(id: String): ApiResult<Unit>
}
