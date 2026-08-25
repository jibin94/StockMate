package com.jibin.stockmate.presentation.staff

import com.jibin.stockmate.domain.model.StaffMember

data class StaffListUiState(
	val isLoading: Boolean = true,
	val staff: List<StaffMember> = emptyList(),
	val errorMessage: String? = null,
	val statusChangeInProgressId: String? = null
)
