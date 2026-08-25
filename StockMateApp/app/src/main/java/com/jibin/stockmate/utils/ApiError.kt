package com.jibin.stockmate.utils

// Mirrors the error envelope from §12.1 of docs/PROJECT_ARCHITECTURE.md, plus the client-only
// cases (no HTTP response at all) called out in §12.4. Network vs ServerUnreachable distinguishes
// "this device has no route to anywhere" (DNS/host resolution failure) from "the request reached
// as far as it could but the backend didn't answer" (connection refused / timed out) — the second
// one is by far the more common case during local dev against an emulator/LAN backend, and telling
// a user "no internet" when their wifi is fine but the backend is down or unreachable is confusing.
sealed interface ApiError {
	data class Http(
		val status: Int,
		val errorCode: String?,
		val message: String,
		val fieldErrors: Map<String, String>? = null
	) : ApiError

	data object Network : ApiError
	data object ServerUnreachable : ApiError
	data object Unknown : ApiError
}

// §12.4 of docs/PROJECT_ARCHITECTURE.md: Android-side handling per status. 401/403 are handled by
// the caller (session clear / non-blocking notice) since they require a navigation side effect
// this pure mapping function shouldn't own — this only produces the user-facing message text.
fun ApiError.toDisplayMessage(): String = when (this) {
	is ApiError.Http -> when (status) {
		401 -> "Session expired. Please log in again."
		403 -> "You don't have permission for this action."
		404 -> message
		409 -> message
		422 -> message
		else -> "Something went wrong. Please try again."
	}
	is ApiError.Network -> "No internet connection. Check your network and try again."
	is ApiError.ServerUnreachable -> "Can't reach the server. Check that it's running and that your device can reach it, then try again."
	is ApiError.Unknown -> "Something went wrong. Please try again."
}
