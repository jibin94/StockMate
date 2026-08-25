package com.jibin.stockmate.data.remote.dto

import kotlinx.serialization.Serializable

// Wire shape of every paginated list endpoint (§12.2 of docs/PROJECT_ARCHITECTURE.md) — distinct
// from ApiEnvelopeDto since the "data" here is always a list, sitting alongside page metadata
// rather than nested under a single-object envelope.
@Serializable
data class PagedEnvelopeDto<T>(
	val success: Boolean = true,
	val data: List<T> = emptyList(),
	val page: Int = 0,
	val size: Int = 20,
	val totalElements: Long = 0,
	val totalPages: Int = 0
)
