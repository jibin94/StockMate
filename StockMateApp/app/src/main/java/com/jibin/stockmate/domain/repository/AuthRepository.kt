package com.jibin.stockmate.domain.repository

import com.jibin.stockmate.domain.model.User
import com.jibin.stockmate.domain.model.UserRole
import com.jibin.stockmate.utils.ApiResult
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
	val isLoggedIn: Flow<Boolean>

	// Cached locally at login time (and backfilled by me()) so role-aware navigation/UI doesn't
	// need a network round-trip just to decide what to show.
	val currentRole: Flow<UserRole?>

	suspend fun login(email: String, password: String): ApiResult<User>
	suspend fun logout()
	suspend fun me(): ApiResult<User>
}
