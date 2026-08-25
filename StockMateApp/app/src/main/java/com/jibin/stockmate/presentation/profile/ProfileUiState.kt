package com.jibin.stockmate.presentation.profile

import com.jibin.stockmate.domain.model.User

data class ProfileUiState(
	val isLoading: Boolean = true,
	val user: User? = null,
	val errorMessage: String? = null,
	val logoutConfirmOpen: Boolean = false
)
