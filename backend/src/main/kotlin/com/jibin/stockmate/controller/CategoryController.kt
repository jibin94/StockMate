package com.jibin.stockmate.controller

import com.jibin.stockmate.dto.category.CategoryRequest
import com.jibin.stockmate.dto.category.CategoryResponse
import com.jibin.stockmate.service.CategoryService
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
@RequestMapping("/api/categories")
class CategoryController(private val categoryService: CategoryService) {

	@GetMapping
	fun list(
		@RequestParam(defaultValue = "0") page: Int,
		@RequestParam(defaultValue = "100") size: Int
	): PagedResponse<CategoryResponse> =
		categoryService.list(PageRequest.of(page, size.coerceIn(1, 100)))

	@GetMapping("/{id}")
	fun get(@PathVariable id: String): ApiResponse<CategoryResponse> =
		ApiResponse.ok(categoryService.get(id))

	// Catalog writes are ADMIN-only (docs/ROLE_MANAGEMENT_ANALYSIS.md decision #1).
	@PostMapping
	@PreAuthorize("hasRole('ADMIN')")
	fun create(@Valid @RequestBody request: CategoryRequest): ResponseEntity<ApiResponse<CategoryResponse>> =
		ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(categoryService.create(request)))

	@PutMapping("/{id}")
	@PreAuthorize("hasRole('ADMIN')")
	fun update(@PathVariable id: String, @Valid @RequestBody request: CategoryRequest): ApiResponse<CategoryResponse> =
		ApiResponse.ok(categoryService.update(id, request))

	// Destructive + irreversible: restricted to ADMIN (§9.3 of docs/PROJECT_ARCHITECTURE.md).
	@DeleteMapping("/{id}")
	@PreAuthorize("hasRole('ADMIN')")
	fun delete(@PathVariable id: String): ApiResponse<Unit?> {
		categoryService.delete(id)
		return ApiResponse.ok(null)
	}
}
