package com.jibin.stockmate.domain.model

// Domain-level mirror of the paginated envelope (§12.2 of docs/PROJECT_ARCHITECTURE.md), shared
// by every paginated repository method (products now, stock transactions/categories later).
data class PagedResult<T>(
	val items: List<T>,
	val page: Int,
	val size: Int,
	val totalElements: Long,
	val totalPages: Int
) {
	val hasMore: Boolean get() = page + 1 < totalPages
}
