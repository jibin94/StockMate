package com.jibin.stockmate.presentation.login

data class LoginUiState(
	val email: String = "",
	val password: String = "",
	val passwordVisible: Boolean = false,
	val isLoading: Boolean = false,
	val errorMessage: String? = null
)
