package com.jibin.stockmate.presentation.products

import com.jibin.stockmate.domain.model.Product
import com.jibin.stockmate.domain.model.ProductStatus

data class ProductsUiState(
	val isAdmin: Boolean = false,
	val query: String = "",
	val statusFilter: ProductStatus? = null,
	val products: List<Product> = emptyList(),
	val totalElements: Long = 0,
	val page: Int = 0, // last page successfully loaded; next request asks for page + 1
	val hasMore: Boolean = false,
	val isLoading: Boolean = false,
	val isLoadingMore: Boolean = false,
	val errorMessage: String? = null,
	val filterSheetOpen: Boolean = false
)
