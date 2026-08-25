package com.jibin.stockmate.dto.user

import com.jibin.stockmate.domain.UserStatus
import jakarta.validation.constraints.NotNull

data class UpdateUserStatusRequest(
	@field:NotNull(message = "Status is required.")
	val status: UserStatus
)
