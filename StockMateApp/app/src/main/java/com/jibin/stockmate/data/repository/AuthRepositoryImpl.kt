package com.jibin.stockmate.data.repository

import com.jibin.stockmate.data.local.TokenStore
import com.jibin.stockmate.data.remote.api.AuthApi
import com.jibin.stockmate.data.remote.dto.auth.LoginRequestDto
import com.jibin.stockmate.data.remote.dto.auth.UserDto
import com.jibin.stockmate.domain.model.User
import com.jibin.stockmate.domain.model.UserRole
import com.jibin.stockmate.domain.model.UserStatus
import com.jibin.stockmate.domain.repository.AuthRepository
import com.jibin.stockmate.utils.ApiError
import com.jibin.stockmate.utils.ApiResult
import com.jibin.stockmate.utils.safeApiCall
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor(
	private val authApi: AuthApi,
	private val tokenStore: TokenStore,
	private val json: Json
) : AuthRepository {

	override val isLoggedIn: Flow<Boolean> = tokenStore.token.map { it != null }
	override val currentRole: Flow<UserRole?> = tokenStore.role.map { it?.let(UserRole::valueOf) }

	override suspend fun login(email: String, password: String): ApiResult<User> {
		val result = safeApiCall(json) { authApi.login(LoginRequestDto(email, password)) }
		return when (result) {
			is ApiResult.Success -> {
				val body = result.data.data
				if (body == null) {
					ApiResult.Error(ApiError.Unknown)
				} else {
					tokenStore.save(body.token)
					tokenStore.saveRole(body.user.role)
					ApiResult.Success(body.user.toDomain())
				}
			}
			is ApiResult.Error -> result
		}
	}

	override suspend fun logout() {
		// Best-effort: local session gets cleared either way, so a failure telling the backend
		// (dead network, server down, etc.) should never block the user from logging out on-device.
		runCatching { safeApiCall(json) { authApi.logout() } }
		tokenStore.clear()
	}

	override suspend fun me(): ApiResult<User> {
		val result = safeApiCall(json) { authApi.me() }
		return when (result) {
			is ApiResult.Success -> {
				val body = result.data.data
				if (body == null) {
					ApiResult.Error(ApiError.Unknown)
				} else {
					// Backfills the cached role for sessions logged in before this field existed.
					tokenStore.saveRole(body.role)
					ApiResult.Success(body.toDomain())
				}
			}
			is ApiResult.Error -> result
		}
	}
}

private fun UserDto.toDomain() = User(id = id, name = name, email = email, role = UserRole.valueOf(role), status = UserStatus.valueOf(status))
