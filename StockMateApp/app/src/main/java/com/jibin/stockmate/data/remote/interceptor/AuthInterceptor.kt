package com.jibin.stockmate.data.remote.interceptor

import com.jibin.stockmate.data.local.TokenStore
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject

// Attaches "Authorization: Bearer <token>" to every request (§9.2 of docs/PROJECT_ARCHITECTURE.md).
// OkHttp interceptors run on a background dispatcher already, so a short runBlocking read from
// DataStore here is the standard, safe way to bridge into this synchronous callback.
class AuthInterceptor @Inject constructor(
	private val tokenStore: TokenStore
) : Interceptor {

	override fun intercept(chain: Interceptor.Chain): Response {
		val token = runBlocking { tokenStore.currentToken() }
		val request = chain.request().newBuilder().apply {
			if (token != null) {
				addHeader("Authorization", "Bearer $token")
			}
		}.build()
		return chain.proceed(request)
	}
}
