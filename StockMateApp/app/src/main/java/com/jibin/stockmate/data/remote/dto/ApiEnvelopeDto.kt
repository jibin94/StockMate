package com.jibin.stockmate.data.remote.dto

import kotlinx.serialization.Serializable

// Wire shape of every successful response body (§12.2 of docs/PROJECT_ARCHITECTURE.md).
@Serializable
data class ApiEnvelopeDto<T>(
	val success: Boolean,
	val data: T? = null
)

// Wire shape of every error response body (§12.1). Kept separate from ApiEnvelopeDto rather than
// unified with a nullable `data` field, since the two are only ever decoded from responses of
// opposite HTTP status (2xx vs non-2xx) and never need to share a decode path.
@Serializable
data class ErrorEnvelopeDto(
	val success: Boolean = false,
	val message: String? = null,
	val errorCode: String? = null,
	val fieldErrors: Map<String, String>? = null
)
