package com.jibin.stockmate.data.remote.api

import com.jibin.stockmate.data.remote.dto.ApiEnvelopeDto
import com.jibin.stockmate.data.remote.dto.PagedEnvelopeDto
import com.jibin.stockmate.data.remote.dto.product.CreateProductRequestDto
import com.jibin.stockmate.data.remote.dto.product.ProductResponseDto
import com.jibin.stockmate.data.remote.dto.product.UpdateProductRequestDto
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PUT
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

// Mirrors §6.2 of docs/PROJECT_ARCHITECTURE.md.
interface ProductApi {
	@GET("api/products")
	suspend fun listProducts(
		@Query("search") search: String? = null,
		@Query("categoryId") categoryId: String? = null,
		@Query("status") status: String? = null,
		@Query("page") page: Int = 0,
		@Query("size") size: Int = 20
	): PagedEnvelopeDto<ProductResponseDto>

	@GET("api/products/{id}")
	suspend fun getProduct(@Path("id") id: String): ApiEnvelopeDto<ProductResponseDto>

	@POST("api/products")
	suspend fun createProduct(@Body request: CreateProductRequestDto): ApiEnvelopeDto<ProductResponseDto>

	@PUT("api/products/{id}")
	suspend fun updateProduct(@Path("id") id: String, @Body request: UpdateProductRequestDto): ApiEnvelopeDto<ProductResponseDto>

	@DELETE("api/products/{id}")
	suspend fun deleteProduct(@Path("id") id: String): ApiEnvelopeDto<Unit>
}
