package com.jibin.stockmate.presentation.stock

import com.jibin.stockmate.domain.model.StockTransaction

data class StockUiState(
	val query: String = "",
	val transactions: List<StockTransaction> = emptyList(),
	val page: Int = 0,
	val hasMore: Boolean = false, // whether there's another page to fetch (drives the "Load more" control)
	val totalElements: Long = 0, // total count from the server, used for the "X of Y" summary label
	val isLoading: Boolean = false, // initial/full load or a reset (e.g. new search) — shows the full-screen spinner
	val isLoadingMore: Boolean = false, // pagination in progress — shows the small spinner at the list's end instead
	val errorMessage: String? = null
)
