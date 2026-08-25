package com.jibin.stockmate.presentation.products

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jibin.stockmate.domain.model.ProductStatus
import com.jibin.stockmate.domain.model.UserRole
import com.jibin.stockmate.domain.repository.AuthRepository
import com.jibin.stockmate.domain.repository.ProductRepository
import com.jibin.stockmate.utils.ApiResult
import com.jibin.stockmate.utils.toDisplayMessage
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

private const val SEARCH_DEBOUNCE_MS = 400L
private const val PAGE_SIZE = 20

@HiltViewModel
class ProductsViewModel @Inject constructor(
	private val productRepository: ProductRepository,
	private val authRepository: AuthRepository
) : ViewModel() {

	private val _uiState = MutableStateFlow(ProductsUiState())
	val uiState: StateFlow<ProductsUiState> = _uiState.asStateFlow()

	private var searchJob: Job? = null

	// No init-time load — ProductsScreen triggers the first (and every subsequent) load from
	// ON_RESUME, so returning from Details/Form after an add/edit/delete refreshes for free.

	init {
		// Cached locally (no network call) — used only to hide admin-only actions (docs/
		// ROLE_MANAGEMENT_ANALYSIS.md §7); the backend enforces the actual restriction independently.
		viewModelScope.launch {
			authRepository.currentRole.collect { role ->
				_uiState.update { it.copy(isAdmin = role == UserRole.ADMIN) }
			}
		}
	}

	fun onQueryChange(value: String) {
		_uiState.update { it.copy(query = value) }
		searchJob?.cancel()
		searchJob = viewModelScope.launch {
			delay(SEARCH_DEBOUNCE_MS)
			loadProducts(reset = true)
		}
	}

	fun openFilterSheet() = _uiState.update { it.copy(filterSheetOpen = true) }

	fun closeFilterSheet() = _uiState.update { it.copy(filterSheetOpen = false) }

	fun onStatusFilterSelected(status: ProductStatus?) {
		_uiState.update { it.copy(statusFilter = status, filterSheetOpen = false) }
		loadProducts(reset = true)
	}

	fun retry() = loadProducts(reset = true)

	fun loadNextPage() {
		val state = _uiState.value
		// Guard against firing a second page request while one is already in flight.
		if (!state.isLoading && !state.isLoadingMore && state.hasMore) {
			loadProducts(reset = false)
		}
	}

	private fun loadProducts(reset: Boolean) {
		viewModelScope.launch {
			val state = _uiState.value
			val targetPage = if (reset) 0 else state.page + 1
			_uiState.update {
				if (reset) it.copy(isLoading = true, errorMessage = null)
				else it.copy(isLoadingMore = true, errorMessage = null)
			}
			val result = productRepository.listProducts(
				search = state.query.trim().ifBlank { null },
				status = state.statusFilter,
				page = targetPage,
				size = PAGE_SIZE
			)
			when (result) {
				is ApiResult.Success -> {
					val paged = result.data
					_uiState.update {
						it.copy(
							isLoading = false,
							isLoadingMore = false,
							// reset (new search/filter/retry) replaces the list; loadNextPage appends.
							products = if (reset) paged.items else it.products + paged.items,
							page = paged.page,
							totalElements = paged.totalElements,
							hasMore = paged.hasMore
						)
					}
				}
				is ApiResult.Error -> _uiState.update {
					it.copy(isLoading = false, isLoadingMore = false, errorMessage = result.error.toDisplayMessage())
				}
			}
		}
	}
}
