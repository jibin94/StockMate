package com.jibin.stockmate.presentation.product_details

import com.jibin.stockmate.domain.model.Product

data class ProductDetailsUiState(
	val isLoading: Boolean = true,
	val isAdmin: Boolean = false,
	val product: Product? = null,
	val errorMessage: String? = null,
	// Two separate flags because they cover different windows: confirmDeleteOpen is the
	// "are you sure?" dialog, deleteInProgress is the actual in-flight delete call after confirming.
	val confirmDeleteOpen: Boolean = false,
	val deleteInProgress: Boolean = false
)
