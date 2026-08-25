package com.jibin.stockmate.dto.user

import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

// newPassword is optional — omit it to leave the password unchanged. This is the "reset staff
// password" affordance (docs/ROLE_MANAGEMENT_ANALYSIS.md decision #3): the Admin sets a new
// password directly, no email/reset-token flow.
data class UpdateUserRequest(
	@field:NotBlank(message = "Name is required.")
	val name: String,
	@field:NotBlank(message = "Email is required.")
	@field:Email(message = "Enter a valid email address.")
	val email: String,
	@field:Size(min = 4, message = "Password must be at least 4 characters.")
	val newPassword: String? = null
)
