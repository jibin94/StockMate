package com.jibin.stockmate.presentation.stock_update

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jibin.stockmate.domain.model.Product
import com.jibin.stockmate.domain.model.StockReason
import com.jibin.stockmate.domain.model.StockTransactionInput
import com.jibin.stockmate.domain.model.TransactionType
import com.jibin.stockmate.domain.model.defaultReasonFor
import com.jibin.stockmate.domain.repository.ProductRepository
import com.jibin.stockmate.domain.repository.StockRepository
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
class StockUpdateViewModel @Inject constructor(
	private val productRepository: ProductRepository,
	private val stockRepository: StockRepository,
	savedStateHandle: SavedStateHandle
) : ViewModel() {

	private val preselectedProductId: String? = savedStateHandle["productId"]
	private val initialType = TransactionType.valueOf(checkNotNull(savedStateHandle["type"]))

	private val _uiState = MutableStateFlow(
		StockUpdateUiState(type = initialType, reason = defaultReasonFor(initialType))
	)
	val uiState: StateFlow<StockUpdateUiState> = _uiState.asStateFlow()

	private val _saved = MutableSharedFlow<Unit>()
	val saved: SharedFlow<Unit> = _saved.asSharedFlow()

	init {
		load()
	}

	// The design's Update screen always shows a product selector (§2.3) — this loads the full
	// catalog for that dropdown rather than a single product, whether reached "cold" (Dashboard's
	// quick action) or preselected (Product Details' Add/Remove stock).
	fun load() {
		viewModelScope.launch {
			_uiState.update { it.copy(isLoading = true, loadErrorMessage = null) }
			when (val result = productRepository.listProducts(size = 200)) {
				is ApiResult.Success -> {
					val options = result.data.items
					// Falls back to the first product when there's no preselection (or it's no longer
					// in the list), so the dropdown never opens empty.
					val selected = options.find { it.id == preselectedProductId } ?: options.firstOrNull()
					_uiState.update {
						it.copy(
							isLoading = false,
							productOptions = options,
							selectedProductId = selected?.id,
							productName = selected?.name.orEmpty(),
							currentStock = selected?.quantity ?: 0
						)
					}
				}
				is ApiResult.Error -> _uiState.update {
					it.copy(isLoading = false, loadErrorMessage = result.error.toDisplayMessage())
				}
			}
		}
	}

	fun onProductSelected(product: Product) = _uiState.update {
		it.copy(
			selectedProductId = product.id,
			productName = product.name,
			currentStock = product.quantity,
			quantity = "",
			errorMessage = null
		)
	}

	fun onTypeChange(type: TransactionType) = _uiState.update {
		it.copy(type = type, reason = defaultReasonFor(type), errorMessage = null)
	}

	// Strip non-digits instead of rejecting the whole input, so pasting "12a" just becomes "12"
	// rather than being ignored outright.
	fun onQuantityChange(value: String) = _uiState.update {
		it.copy(quantity = value.filter { c -> c.isDigit() }, errorMessage = null)
	}

	fun increment() = _uiState.update { it.copy(quantity = ((it.quantity.toIntOrNull() ?: 0) + 1).toString()) }

	fun decrement() = _uiState.update { it.copy(quantity = maxOf(0, (it.quantity.toIntOrNull() ?: 0) - 1).toString()) }

	fun onReasonChange(reason: StockReason) = _uiState.update { it.copy(reason = reason) }

	fun onNotesChange(value: String) = _uiState.update { it.copy(notes = value) }

	fun submit() {
		// Validate synchronously against current state before touching isSaving/coroutine —
		// keeps invalid submits from ever flipping the button into its loading state.
		val state = _uiState.value
		val selectedProductId = state.selectedProductId
		if (selectedProductId == null) {
			_uiState.update { it.copy(errorMessage = "Choose a product first.") }
			return
		}
		val qty = state.quantity.toIntOrNull()
		if (qty == null || qty <= 0) {
			_uiState.update { it.copy(errorMessage = "Enter a quantity of at least 1.") }
			return
		}
		viewModelScope.launch {
			_uiState.update { it.copy(isSaving = true, errorMessage = null) }
			val input = StockTransactionInput(
				productId = selectedProductId,
				type = state.type,
				quantity = qty,
				reason = state.reason,
				notes = state.notes.trim().ifBlank { null }
			)
			when (val result = stockRepository.recordTransaction(input)) {
				is ApiResult.Success -> _saved.emit(Unit)
				is ApiResult.Error -> _uiState.update {
					it.copy(isSaving = false, errorMessage = result.error.toDisplayMessage())
				}
			}
		}
	}
}
