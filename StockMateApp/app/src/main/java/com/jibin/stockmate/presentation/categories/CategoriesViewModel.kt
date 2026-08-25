package com.jibin.stockmate.presentation.categories

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jibin.stockmate.domain.model.Category
import com.jibin.stockmate.domain.repository.CategoryRepository
import com.jibin.stockmate.utils.ApiError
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
class CategoriesViewModel @Inject constructor(
	private val categoryRepository: CategoryRepository
) : ViewModel() {

	private val _uiState = MutableStateFlow(CategoriesUiState())
	val uiState: StateFlow<CategoriesUiState> = _uiState.asStateFlow()

	init {
		load()
	}

	fun load() {
		viewModelScope.launch {
			_uiState.update { it.copy(isLoading = true, errorMessage = null) }
			when (val result = categoryRepository.listCategories()) {
				is ApiResult.Success -> _uiState.update { it.copy(isLoading = false, categories = result.data) }
				is ApiResult.Error -> _uiState.update {
					it.copy(isLoading = false, errorMessage = result.error.toDisplayMessage())
				}
			}
		}
	}

	fun openAddDialog() = _uiState.update {
		it.copy(
			dialogOpen = true,
			editingCategoryId = null,
			dialogName = "",
			dialogDescription = "",
			dialogNameError = null,
			dialogErrorMessage = null
		)
	}

	fun openEditDialog(category: Category) = _uiState.update {
		it.copy(
			dialogOpen = true,
			editingCategoryId = category.id,
			dialogName = category.name,
			dialogDescription = category.description.orEmpty(),
			dialogNameError = null,
			dialogErrorMessage = null
		)
	}

	fun closeDialog() = _uiState.update { it.copy(dialogOpen = false) }

	fun onDialogNameChange(value: String) = _uiState.update { it.copy(dialogName = value, dialogNameError = null) }

	fun onDialogDescriptionChange(value: String) = _uiState.update { it.copy(dialogDescription = value) }

	fun saveDialog() {
		val state = _uiState.value
		// Validate synchronously before touching the network — avoids a round trip just to find out
		// the name field is empty.
		if (state.dialogName.isBlank()) {
			_uiState.update { it.copy(dialogNameError = "Category name is required.") }
			return
		}
		viewModelScope.launch {
			_uiState.update { it.copy(dialogSaving = true, dialogErrorMessage = null, dialogNameError = null) }
			val name = state.dialogName.trim()
			val description = state.dialogDescription.trim().ifBlank { null }
			val result = if (state.editingCategoryId != null) {
				categoryRepository.updateCategory(state.editingCategoryId, name, description)
			} else {
				categoryRepository.createCategory(name, description)
			}
			when (result) {
				is ApiResult.Success -> {
					// No optimistic update — just close the dialog and re-fetch so the list reflects
					// whatever the server actually persisted.
					_uiState.update { it.copy(dialogSaving = false, dialogOpen = false) }
					load()
				}
				is ApiResult.Error -> {
					val httpError = result.error as? ApiError.Http
					val isDuplicate = httpError?.errorCode == "DUPLICATE_CATEGORY"
					_uiState.update {
						it.copy(
							dialogSaving = false,
							// Duplicate name is shown inline under the field instead of the generic
							// dialog error banner, since it's actionable right there.
							dialogNameError = if (isDuplicate) httpError?.message else null,
							dialogErrorMessage = if (!isDuplicate) result.error.toDisplayMessage() else null
						)
					}
				}
			}
		}
	}

	fun askDelete(category: Category) = _uiState.update { it.copy(deleteTarget = category, deleteErrorMessage = null) }

	fun cancelDelete() = _uiState.update { it.copy(deleteTarget = null, deleteErrorMessage = null) }

	fun confirmDelete() {
		val target = _uiState.value.deleteTarget ?: return
		viewModelScope.launch {
			_uiState.update { it.copy(deleteInProgress = true, deleteErrorMessage = null) }
			when (val result = categoryRepository.deleteCategory(target.id)) {
				is ApiResult.Success -> {
					_uiState.update { it.copy(deleteInProgress = false, deleteTarget = null) }
					load()
				}
				// Deliberately kept open (deleteTarget stays set) so the CATEGORY_IN_USE message
				// renders inside the same confirm dialog instead of a separate error state.
				is ApiResult.Error -> _uiState.update {
					it.copy(deleteInProgress = false, deleteErrorMessage = result.error.toDisplayMessage())
				}
			}
		}
	}
}
