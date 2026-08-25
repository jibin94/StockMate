package com.jibin.stockmate.web

import org.springframework.data.domain.Page

// Shared shape for every paginated list endpoint (§12.2 of docs/PROJECT_ARCHITECTURE.md).
data class PagedResponse<T>(
	val success: Boolean = true,
	val data: List<T>,
	val page: Int,
	val size: Int,
	val totalElements: Long,
	val totalPages: Int
) {
	companion object {
		fun <T, R> of(page: Page<T>, mapper: (T) -> R): PagedResponse<R> = PagedResponse(
			data = page.content.map(mapper),
			page = page.number,
			size = page.size,
			totalElements = page.totalElements,
			totalPages = page.totalPages
		)
	}
}
