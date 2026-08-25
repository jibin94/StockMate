package com.jibin.stockmate.utils

import com.jibin.stockmate.data.remote.dto.ErrorEnvelopeDto
import kotlinx.serialization.json.Json
import retrofit2.HttpException
import java.io.IOException
import java.net.UnknownHostException

// Every Retrofit call in a repository goes through this so exceptions never leak past the data
// layer (§10.2 of docs/PROJECT_ARCHITECTURE.md) — a non-2xx response still has a valid JSON error
// body (§12.1), so it's parsed here rather than discarded.
suspend fun <T> safeApiCall(json: Json, call: suspend () -> T): ApiResult<T> {
	return try {
		ApiResult.Success(call())
	} catch (e: HttpException) {
		val body = e.response()?.errorBody()?.string()
		val parsed = body?.let { runCatching { json.decodeFromString<ErrorEnvelopeDto>(it) }.getOrNull() }
		ApiResult.Error(
			ApiError.Http(
				status = e.code(),
				errorCode = parsed?.errorCode,
				message = parsed?.message ?: "Something went wrong.",
				fieldErrors = parsed?.fieldErrors
			)
		)
	} catch (e: UnknownHostException) {
		// Hostname didn't resolve at all — the device has no usable network path, not just a
		// server that isn't answering.
		ApiResult.Error(ApiError.Network)
	} catch (e: IOException) {
		// Host resolved but the request never got a response: connection refused, timed out, or
		// dropped mid-flight. The backend is down, not running, or unreachable at the configured
		// BASE_URL — not the device's internet connection.
		ApiResult.Error(ApiError.ServerUnreachable)
	} catch (e: Exception) {
		ApiResult.Error(ApiError.Unknown)
	}
}
