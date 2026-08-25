package com.jibin.stockmate.presentation.product_form

import com.jibin.stockmate.domain.model.Category

enum class ProductFormMode { ADD, EDIT }

data class ProductFormUiState(
	val mode: ProductFormMode = ProductFormMode.ADD,
	val isLoading: Boolean = true,
	val isSaving: Boolean = false,
	val categories: List<Category> = emptyList(),
	val name: String = "",
	val sku: String = "",
	val categoryId: String? = null,
	// Numeric fields are kept as raw strings (not Double/Int) so the text fields can hold
	// in-progress/invalid input without losing what the user typed; parsed on save.
	val price: String = "",
	val quantity: String = "0",
	val minimumStock: String = "0",
	val description: String = "",
	val fieldErrors: Map<String, String> = emptyMap(),
	val errorMessage: String? = null
)
