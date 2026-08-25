package com.jibin.stockmate.presentation.stock

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jibin.stockmate.domain.repository.StockRepository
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
class StockViewModel @Inject constructor(
	private val stockRepository: StockRepository
) : ViewModel() {

	private val _uiState = MutableStateFlow(StockUiState())
	val uiState: StateFlow<StockUiState> = _uiState.asStateFlow()

	private var searchJob: Job? = null

	fun onQueryChange(value: String) {
		_uiState.update { it.copy(query = value) }
		// Cancel any pending search so only the latest keystroke actually fires a request
		// after the debounce window.
		searchJob?.cancel()
		searchJob = viewModelScope.launch {
			delay(SEARCH_DEBOUNCE_MS)
			load(reset = true)
		}
	}

	fun retry() = load(reset = true)

	fun loadNextPage() {
		val state = _uiState.value
		// Guard against duplicate page loads from rapid scroll/tap while a request is already in flight.
		if (!state.isLoading && !state.isLoadingMore && state.hasMore) {
			load(reset = false)
		}
	}

	// reset = true restarts from page 0 (new search/retry); reset = false appends the next page (infinite scroll).
	fun load(reset: Boolean) {
		viewModelScope.launch {
			val state = _uiState.value
			val targetPage = if (reset) 0 else state.page + 1
			_uiState.update {
				if (reset) it.copy(isLoading = true, errorMessage = null) else it.copy(isLoadingMore = true, errorMessage = null)
			}
			val result = stockRepository.listTransactions(
				search = state.query.trim().ifBlank { null },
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
							transactions = if (reset) paged.items else it.transactions + paged.items,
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
