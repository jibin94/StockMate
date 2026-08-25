package com.jibin.stockmate.presentation.product_details

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jibin.stockmate.domain.model.UserRole
import com.jibin.stockmate.domain.repository.AuthRepository
import com.jibin.stockmate.domain.repository.ProductRepository
import com.jibin.stockmate.utils.ApiResult
import com.jibin.stockmate.utils.toDisplayMessage
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProductDetailsViewModel @Inject constructor(
	private val productRepository: ProductRepository,
	private val authRepository: AuthRepository,
	savedStateHandle: SavedStateHandle
) : ViewModel() {

	private val productId: String = checkNotNull(savedStateHandle["productId"])

	private val _uiState = MutableStateFlow(ProductDetailsUiState())
	val uiState: StateFlow<ProductDetailsUiState> = _uiState.asStateFlow()

	private val _deleted = MutableSharedFlow<Unit>()
	val deleted: SharedFlow<Unit> = _deleted.asSharedFlow()

	init {
		// currentRole is a hot flow, not a one-shot fetch — keeps isAdmin in sync if the role
		// ever changes without needing a manual refresh.
		viewModelScope.launch {
			authRepository.currentRole.collect { role ->
				_uiState.update { it.copy(isAdmin = role == UserRole.ADMIN) }
			}
		}
	}

	// No init-time load — ProductDetailsScreen triggers load() from ON_RESUME instead (same
	// reasoning as ProductsViewModel), so returning here after editing shows the saved changes
	// instead of the stale copy fetched before the edit.
	fun load() {
		viewModelScope.launch {
			_uiState.update { it.copy(isLoading = true, errorMessage = null) }
			when (val result = productRepository.getProduct(productId)) {
				is ApiResult.Success -> _uiState.update { it.copy(isLoading = false, product = result.data) }
				is ApiResult.Error -> _uiState.update {
					it.copy(isLoading = false, errorMessage = result.error.toDisplayMessage())
				}
			}
		}
	}

	fun askDelete() = _uiState.update { it.copy(confirmDeleteOpen = true) }

	fun cancelDelete() = _uiState.update { it.copy(confirmDeleteOpen = false) }

	fun confirmDelete() {
		viewModelScope.launch {
			_uiState.update { it.copy(deleteInProgress = true, confirmDeleteOpen = false) }
			when (val result = productRepository.deleteProduct(productId)) {
				is ApiResult.Success -> _deleted.emit(Unit)
				is ApiResult.Error -> _uiState.update {
					it.copy(deleteInProgress = false, errorMessage = result.error.toDisplayMessage())
				}
			}
		}
	}
}
