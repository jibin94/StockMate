package com.jibin.stockmate.data.remote.api

import com.jibin.stockmate.data.remote.dto.ApiEnvelopeDto
import com.jibin.stockmate.data.remote.dto.auth.LoginRequestDto
import com.jibin.stockmate.data.remote.dto.auth.LoginResponseDto
import com.jibin.stockmate.data.remote.dto.auth.UserDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

// Mirrors §6.1 of docs/PROJECT_ARCHITECTURE.md exactly.
interface AuthApi {
	@POST("api/auth/login")
	suspend fun login(@Body request: LoginRequestDto): ApiEnvelopeDto<LoginResponseDto>

	@POST("api/auth/logout")
	suspend fun logout(): ApiEnvelopeDto<Unit>

	@GET("api/auth/me")
	suspend fun me(): ApiEnvelopeDto<UserDto>
}
