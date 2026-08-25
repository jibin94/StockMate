package com.jibin.stockmate.domain.repository

import com.jibin.stockmate.domain.model.Dashboard
import com.jibin.stockmate.utils.ApiResult

interface DashboardRepository {
	suspend fun getDashboard(): ApiResult<Dashboard>
}
