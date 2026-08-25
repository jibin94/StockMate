package com.jibin.stockmate.web

// Consistent response envelope for every endpoint (§12 of docs/PROJECT_ARCHITECTURE.md).
// Null fields are dropped from the JSON by the global Jackson config (default-property-inclusion: non_null),
// so a success body is just {success, data} and an error body is just {success, message, errorCode[, fieldErrors]}.
data class ApiResponse<T>(
	val success: Boolean,
	val data: T? = null,
	val message: String? = null,
	val errorCode: String? = null,
	val fieldErrors: Map<String, String>? = null
) {
	companion object {
		fun <T> ok(data: T): ApiResponse<T> = ApiResponse(success = true, data = data)

		fun error(message: String, errorCode: String, fieldErrors: Map<String, String>? = null): ApiResponse<Nothing?> =
			ApiResponse(success = false, data = null, message = message, errorCode = errorCode, fieldErrors = fieldErrors)
	}
}
