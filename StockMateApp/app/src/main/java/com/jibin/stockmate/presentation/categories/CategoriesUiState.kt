package com.jibin.stockmate.presentation.categories

import com.jibin.stockmate.domain.model.Category

data class CategoriesUiState(
	val isLoading: Boolean = true,
	val categories: List<Category> = emptyList(),
	val errorMessage: String? = null,

	// Add/edit dialog — null editingCategoryId means "creating new".
	val dialogOpen: Boolean = false,
	val editingCategoryId: String? = null,
	val dialogName: String = "",
	val dialogDescription: String = "",
	val dialogSaving: Boolean = false,
	val dialogNameError: String? = null,
	val dialogErrorMessage: String? = null,

	// Delete confirmation.
	val deleteTarget: Category? = null,
	val deleteInProgress: Boolean = false,
	val deleteErrorMessage: String? = null
)
