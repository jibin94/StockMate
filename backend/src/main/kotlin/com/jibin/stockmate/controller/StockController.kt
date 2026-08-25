package com.jibin.stockmate.controller

import com.jibin.stockmate.domain.TransactionType
import com.jibin.stockmate.dto.stock.CreateStockTransactionRequest
import com.jibin.stockmate.dto.stock.StockTransactionResponse
import com.jibin.stockmate.security.SecurityUser
import com.jibin.stockmate.service.StockService
import com.jibin.stockmate.web.ApiResponse
import com.jibin.stockmate.web.PagedResponse
import jakarta.validation.Valid
import org.springframework.data.domain.PageRequest
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/stock")
class StockController(private val stockService: StockService) {

	@PostMapping
	fun record(
		@Valid @RequestBody request: CreateStockTransactionRequest,
		@AuthenticationPrincipal securityUser: SecurityUser
	): ResponseEntity<ApiResponse<StockTransactionResponse>> =
		ResponseEntity.status(HttpStatus.CREATED)
			.body(ApiResponse.ok(stockService.record(request, securityUser.user.id!!)))

	@GetMapping("/transactions")
	fun list(
		@RequestParam(required = false) productId: String?,
		@RequestParam(required = false) type: TransactionType?,
		@RequestParam(required = false) search: String?,
		@RequestParam(defaultValue = "0") page: Int,
		@RequestParam(defaultValue = "20") size: Int
	): PagedResponse<StockTransactionResponse> =
		stockService.list(productId, type, search, PageRequest.of(page, size.coerceIn(1, 100)))

	@GetMapping("/transactions/{id}")
	fun get(@PathVariable id: String): ApiResponse<StockTransactionResponse> =
		ApiResponse.ok(stockService.get(id))
}
