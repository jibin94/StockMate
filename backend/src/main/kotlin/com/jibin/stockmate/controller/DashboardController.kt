package com.jibin.stockmate.controller

import com.jibin.stockmate.dto.dashboard.DashboardResponse
import com.jibin.stockmate.service.DashboardService
import com.jibin.stockmate.web.ApiResponse
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/dashboard")
class DashboardController(private val dashboardService: DashboardService) {

	@GetMapping
	fun summary(): ApiResponse<DashboardResponse> = ApiResponse.ok(dashboardService.summary())
}
