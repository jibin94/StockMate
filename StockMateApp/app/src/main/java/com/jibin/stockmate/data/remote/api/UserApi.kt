package com.jibin.stockmate.data.remote.api

import com.jibin.stockmate.data.remote.dto.ApiEnvelopeDto
import com.jibin.stockmate.data.remote.dto.PagedEnvelopeDto
import com.jibin.stockmate.data.remote.dto.user.CreateUserRequestDto
import com.jibin.stockmate.data.remote.dto.user.UpdateUserRequestDto
import com.jibin.stockmate.data.remote.dto.user.UpdateUserStatusRequestDto
import com.jibin.stockmate.data.remote.dto.user.UserResponseDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

// Staff management — ADMIN-only on the backend (docs/ROLE_MANAGEMENT_ANALYSIS.md §7).
interface UserApi {
	@GET("api/users")
	suspend fun listUsers(
		@Query("page") page: Int = 0,
		@Query("size") size: Int = 100
	): PagedEnvelopeDto<UserResponseDto>

	@GET("api/users/{id}")
	suspend fun getUser(@Path("id") id: String): ApiEnvelopeDto<UserResponseDto>

	@POST("api/users")
	suspend fun createUser(@Body request: CreateUserRequestDto): ApiEnvelopeDto<UserResponseDto>

	@PUT("api/users/{id}")
	suspend fun updateUser(@Path("id") id: String, @Body request: UpdateUserRequestDto): ApiEnvelopeDto<UserResponseDto>

	@PATCH("api/users/{id}/status")
	suspend fun updateUserStatus(@Path("id") id: String, @Body request: UpdateUserStatusRequestDto): ApiEnvelopeDto<UserResponseDto>
}
