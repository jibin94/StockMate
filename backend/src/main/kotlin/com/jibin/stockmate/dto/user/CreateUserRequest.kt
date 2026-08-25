package com.jibin.stockmate.dto.user

import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

// No `role` field on purpose — the service layer always assigns Role.STAFF for accounts created
// through this endpoint (docs/ROLE_MANAGEMENT_ANALYSIS.md §7), so the Admin UI has no way to
// submit role=ADMIN and accidentally create a second administrator.
data class CreateUserRequest(
	@field:NotBlank(message = "Name is required.")
	val name: String,
	@field:NotBlank(message = "Email is required.")
	@field:Email(message = "Enter a valid email address.")
	val email: String,
	@field:NotBlank(message = "Password is required.")
	@field:Size(min = 4, message = "Password must be at least 4 characters.")
	val password: String
)
