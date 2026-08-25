package com.jibin.stockmate.presentation.staff

enum class StaffFormMode { ADD, EDIT }

data class StaffFormUiState(
	val mode: StaffFormMode = StaffFormMode.ADD,
	val isLoading: Boolean = true,
	val isSaving: Boolean = false,
	val name: String = "",
	val email: String = "",
	val password: String = "",
	val confirmPassword: String = "",
	val fieldErrors: Map<String, String> = emptyMap(),
	val errorMessage: String? = null
)
