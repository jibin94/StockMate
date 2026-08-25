package com.jibin.stockmate.data.remote.api

import com.jibin.stockmate.data.remote.dto.ApiEnvelopeDto
import com.jibin.stockmate.data.remote.dto.dashboard.DashboardResponseDto
import retrofit2.http.GET

// Mirrors §6.5 of docs/PROJECT_ARCHITECTURE.md.
interface DashboardApi {
	@GET("api/dashboard")
	suspend fun getDashboard(): ApiEnvelopeDto<DashboardResponseDto>
}
