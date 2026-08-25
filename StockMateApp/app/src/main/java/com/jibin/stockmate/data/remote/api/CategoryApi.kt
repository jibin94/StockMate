package com.jibin.stockmate.data.remote.api

import com.jibin.stockmate.data.remote.dto.ApiEnvelopeDto
import com.jibin.stockmate.data.remote.dto.PagedEnvelopeDto
import com.jibin.stockmate.data.remote.dto.category.CategoryRequestDto
import com.jibin.stockmate.data.remote.dto.category.CategoryResponseDto
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PUT
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

// Mirrors §6.3 of docs/PROJECT_ARCHITECTURE.md.
interface CategoryApi {
	@GET("api/categories")
	suspend fun listCategories(
		@Query("page") page: Int = 0,
		@Query("size") size: Int = 100
	): PagedEnvelopeDto<CategoryResponseDto>

	@POST("api/categories")
	suspend fun createCategory(@Body request: CategoryRequestDto): ApiEnvelopeDto<CategoryResponseDto>

	@PUT("api/categories/{id}")
	suspend fun updateCategory(@Path("id") id: String, @Body request: CategoryRequestDto): ApiEnvelopeDto<CategoryResponseDto>

	@DELETE("api/categories/{id}")
	suspend fun deleteCategory(@Path("id") id: String): ApiEnvelopeDto<Unit>
}
