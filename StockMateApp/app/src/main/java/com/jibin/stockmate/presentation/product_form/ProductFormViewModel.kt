package com.jibin.stockmate.presentation.product_form

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jibin.stockmate.domain.model.ProductInput
import com.jibin.stockmate.domain.repository.CategoryRepository
import com.jibin.stockmate.domain.repository.ProductRepository
import com.jibin.stockmate.utils.ApiError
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
class ProductFormViewModel @Inject constructor(
	private val productRepository: ProductRepository,
	private val categoryRepository: CategoryRepository,
	savedStateHandle: SavedStateHandle
) : ViewModel() {

	// Null means "add product" mode; a non-null id means we're editing that existing product.
	private val productId: String? = savedStateHandle["productId"]

	private val _uiState = MutableStateFlow(
		ProductFormUiState(mode = if (productId != null) ProductFormMode.EDIT else ProductFormMode.ADD)
	)
	val uiState: StateFlow<ProductFormUiState> = _uiState.asStateFlow()

	private val _saved = MutableSharedFlow<Unit>()
	val saved: SharedFlow<Unit> = _saved.asSharedFlow()

	init {
		load()
	}

	private fun load() {
		viewModelScope.launch {
			_uiState.update { it.copy(isLoading = true, errorMessage = null) }

			val categories = when (val result = categoryRepository.listCategories()) {
				is ApiResult.Success -> result.data
				is ApiResult.Error -> emptyList()
			}

			var loadError: String? = null
			var prefillName: String? = null
			var prefillSku: String? = null
			var prefillCategoryId: String? = null
			var prefillPrice: String? = null
			var prefillQuantity: String? = null
			var prefillMinimumStock: String? = null
			var prefillDescription: String? = null

			if (productId != null) {
				when (val result = productRepository.getProduct(productId)) {
					is ApiResult.Success -> {
						val product = result.data
						prefillName = product.name
						prefillSku = product.sku
						prefillCategoryId = product.categoryId
						prefillPrice = product.price.toString()
						prefillQuantity = product.quantity.toString()
						prefillMinimumStock = product.minimumStock.toString()
						prefillDescription = product.description.orEmpty()
					}
					is ApiResult.Error -> loadError = result.error.toDisplayMessage()
				}
			}

			// Prefill vars stay null in ADD mode (or on load failure), so falling back to
			// `current.*` here just keeps whatever the user already typed instead of blanking it.
			_uiState.update { current ->
				current.copy(
					isLoading = false,
					categories = categories,
					errorMessage = loadError,
					name = prefillName ?: current.name,
					sku = prefillSku ?: current.sku,
					categoryId = prefillCategoryId ?: current.categoryId ?: categories.firstOrNull()?.id,
					price = prefillPrice ?: current.price,
					quantity = prefillQuantity ?: current.quantity,
					minimumStock = prefillMinimumStock ?: current.minimumStock,
					description = prefillDescription ?: current.description
				)
			}
		}
	}

	fun onNameChange(value: String) = _uiState.update { it.copy(name = value, fieldErrors = it.fieldErrors - "name") }
	fun onSkuChange(value: String) = _uiState.update { it.copy(sku = value, fieldErrors = it.fieldErrors - "sku") }
	fun onCategorySelected(categoryId: String) = _uiState.update { it.copy(categoryId = categoryId) }
	fun onPriceChange(value: String) = _uiState.update { it.copy(price = value, fieldErrors = it.fieldErrors - "price") }
	fun onQuantityChange(value: String) = _uiState.update { it.copy(quantity = value) }
	fun onMinimumStockChange(value: String) = _uiState.update { it.copy(minimumStock = value) }
	fun onDescriptionChange(value: String) = _uiState.update { it.copy(description = value) }

	// Double-submit is prevented on the UI side (Save button is disabled while isSaving is true);
	// this function itself doesn't re-guard against being called again mid-save.
	fun save() {
		val state = _uiState.value
		val categoryId = state.categoryId
		val price = state.price.toDoubleOrNull()
		val fieldErrors = buildMap {
			if (state.name.isBlank()) put("name", "Product name is required.")
			if (state.sku.isBlank()) put("sku", "SKU is required.")
			if (price == null || price <= 0) put("price", "Enter a selling price greater than 0.")
		}
		// Category has no inline field error slot in the UI, so it's surfaced via errorMessage instead.
		if (fieldErrors.isNotEmpty() || categoryId == null) {
			_uiState.update {
				it.copy(
					fieldErrors = fieldErrors,
					errorMessage = if (categoryId == null) "Choose a category." else null
				)
			}
			return
		}

		val input = ProductInput(
			name = state.name.trim(),
			sku = state.sku.trim(),
			categoryId = categoryId,
			price = price!!, // safe: the validation above already returned if price was null/invalid
			quantity = state.quantity.toIntOrNull() ?: 0,
			minimumStock = state.minimumStock.toIntOrNull() ?: 0,
			description = state.description.trim().ifBlank { null }
		)

		viewModelScope.launch {
			_uiState.update { it.copy(isSaving = true, errorMessage = null, fieldErrors = emptyMap()) }
			val result = if (state.mode == ProductFormMode.EDIT && productId != null) {
				productRepository.updateProduct(productId, input)
			} else {
				productRepository.createProduct(input)
			}
			when (result) {
				is ApiResult.Success -> _saved.emit(Unit)
				is ApiResult.Error -> {
					val error = result.error
					val serverFieldErrors = (error as? ApiError.Http)?.fieldErrors
					// Backend doesn't always tag a duplicate SKU as a field error, so map that error
					// code to the sku field ourselves to show it inline like the other field errors.
					val duplicateSkuError = if ((error as? ApiError.Http)?.errorCode == "DUPLICATE_SKU") {
						mapOf("sku" to error.message)
					} else null
					val resolvedFieldErrors = serverFieldErrors ?: duplicateSkuError ?: emptyMap()
					_uiState.update {
						it.copy(
							isSaving = false,
							fieldErrors = resolvedFieldErrors,
							errorMessage = if (resolvedFieldErrors.isEmpty()) error.toDisplayMessage() else null
						)
					}
				}
			}
		}
	}
}
