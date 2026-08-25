package com.jibin.stockmate.utils

// Every repository call returns this instead of throwing, so ViewModels never handle raw
// exceptions (§10.2 of docs/PROJECT_ARCHITECTURE.md).
sealed interface ApiResult<out T> {
	data class Success<T>(val data: T) : ApiResult<T>
	data class Error(val error: ApiError) : ApiResult<Nothing>
}
