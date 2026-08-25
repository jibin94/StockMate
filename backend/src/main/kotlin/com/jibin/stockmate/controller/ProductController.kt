package com.jibin.stockmate.controller

import com.jibin.stockmate.domain.ProductStatus
import com.jibin.stockmate.dto.product.CreateProductRequest
import com.jibin.stockmate.dto.product.ProductResponse
import com.jibin.stockmate.dto.product.UpdateProductRequest
import com.jibin.stockmate.service.ProductService
import com.jibin.stockmate.web.ApiResponse
import com.jibin.stockmate.web.PagedResponse
import jakarta.validation.Valid
import org.springframework.data.domain.PageRequest
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/products")
class ProductController(private val productService: ProductService) {

	@GetMapping
	fun list(
		@RequestParam(required = false) search: String?,
		@RequestParam(required = false) categoryId: String?,
		@RequestParam(required = false) status: ProductStatus?,
		@RequestParam(defaultValue = "0") page: Int,
		@RequestParam(defaultValue = "20") size: Int
	): PagedResponse<ProductResponse> =
		productService.list(search, categoryId, status, PageRequest.of(page, size.coerceIn(1, 100)))

	@GetMapping("/{id}")
	fun get(@PathVariable id: String): ApiResponse<ProductResponse> =
		ApiResponse.ok(productService.get(id))

	// Catalog writes are ADMIN-only (docs/ROLE_MANAGEMENT_ANALYSIS.md decision #1) — STAFF keeps
	// view/stock-in/stock-out/history but doesn't create or edit the catalog itself.
	@PostMapping
	@PreAuthorize("hasRole('ADMIN')")
	fun create(@Valid @RequestBody request: CreateProductRequest): ResponseEntity<ApiResponse<ProductResponse>> =
		ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(productService.create(request)))

	@PutMapping("/{id}")
	@PreAuthorize("hasRole('ADMIN')")
	fun update(@PathVariable id: String, @Valid @RequestBody request: UpdateProductRequest): ApiResponse<ProductResponse> =
		ApiResponse.ok(productService.update(id, request))

	// Destructive + irreversible: restricted to ADMIN (§9.3 of docs/PROJECT_ARCHITECTURE.md).
	@DeleteMapping("/{id}")
	@PreAuthorize("hasRole('ADMIN')")
	fun delete(@PathVariable id: String): ApiResponse<Unit?> {
		productService.delete(id)
		return ApiResponse.ok(null)
	}
}
