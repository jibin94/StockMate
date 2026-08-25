package com.jibin.stockmate.controller

import com.jibin.stockmate.dto.auth.UserResponse
import com.jibin.stockmate.dto.user.CreateUserRequest
import com.jibin.stockmate.dto.user.UpdateUserRequest
import com.jibin.stockmate.dto.user.UpdateUserStatusRequest
import com.jibin.stockmate.service.UserService
import com.jibin.stockmate.web.ApiResponse
import com.jibin.stockmate.web.PagedResponse
import jakarta.validation.Valid
import org.springframework.data.domain.PageRequest
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PatchMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

// Staff management — every endpoint here is ADMIN-only (docs/ROLE_MANAGEMENT_ANALYSIS.md §7).
// Scoped to STAFF accounts only; there is no way to list/create/edit ADMIN accounts through this
// API (see UserService's findStaffOrThrow).
@RestController
@RequestMapping("/api/users")
@PreAuthorize("hasRole('ADMIN')")
class UserController(private val userService: UserService) {

	@GetMapping
	fun list(
		@RequestParam(defaultValue = "0") page: Int,
		@RequestParam(defaultValue = "20") size: Int
	): PagedResponse<UserResponse> =
		userService.list(PageRequest.of(page, size.coerceIn(1, 100)))

	@GetMapping("/{id}")
	fun get(@PathVariable id: String): ApiResponse<UserResponse> =
		ApiResponse.ok(userService.get(id))

	@PostMapping
	fun create(@Valid @RequestBody request: CreateUserRequest): ResponseEntity<ApiResponse<UserResponse>> =
		ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(userService.create(request)))

	@PutMapping("/{id}")
	fun update(@PathVariable id: String, @Valid @RequestBody request: UpdateUserRequest): ApiResponse<UserResponse> =
		ApiResponse.ok(userService.update(id, request))

	@PatchMapping("/{id}/status")
	fun updateStatus(@PathVariable id: String, @Valid @RequestBody request: UpdateUserStatusRequest): ApiResponse<UserResponse> =
		ApiResponse.ok(userService.updateStatus(id, request))
}
