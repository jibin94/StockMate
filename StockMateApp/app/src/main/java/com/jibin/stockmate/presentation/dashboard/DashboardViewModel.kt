package com.jibin.stockmate.presentation.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jibin.stockmate.domain.model.UserRole
import com.jibin.stockmate.domain.repository.AuthRepository
import com.jibin.stockmate.domain.repository.DashboardRepository
import com.jibin.stockmate.utils.ApiResult
import com.jibin.stockmate.utils.toDisplayMessage
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DashboardViewModel @Inject constructor(
	private val dashboardRepository: DashboardRepository,
	private val authRepository: AuthRepository
) : ViewModel() {

	private val _uiState = MutableStateFlow(DashboardUiState())
	val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

	init {
		load()
	}

	fun load() {
		viewModelScope.launch {
			_uiState.update { it.copy(isLoading = true, errorMessage = null) }
			when (val userResult = authRepository.me()) {
				is ApiResult.Success -> _uiState.update {
					it.copy(userName = userResult.data.name, isAdmin = userResult.data.role == UserRole.ADMIN)
				}
				is ApiResult.Error -> Unit // Greeting just falls back to no name — not worth failing the whole screen over.
			}
			when (val result = dashboardRepository.getDashboard()) {
				is ApiResult.Success -> _uiState.update {
					it.copy(
						isLoading = false,
						totalProducts = result.data.totalProducts,
						totalStock = result.data.totalStock,
						lowStockCount = result.data.lowStockCount,
						todayChangeCount = result.data.todayChangeCount,
						totalStaff = result.data.totalStaff,
						lowStockProducts = result.data.lowStockProducts,
						recentTransactions = result.data.recentTransactions
					)
				}
				is ApiResult.Error -> _uiState.update {
					it.copy(isLoading = false, errorMessage = result.error.toDisplayMessage())
				}
			}
		}
	}
}
