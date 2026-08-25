package com.jibin.stockmate.data.local

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

// Plain DataStore, not EncryptedSharedPreferences — sufficient for this learning project's threat
// model (§9.2/§13 of docs/PROJECT_ARCHITECTURE.md leave the exact storage mechanism to either).
class TokenStore(private val dataStore: DataStore<Preferences>) {

	private val tokenKey = stringPreferencesKey("auth_token")
	private val roleKey = stringPreferencesKey("auth_role")

	val token: Flow<String?> = dataStore.data.map { it[tokenKey] }

	// Cached alongside the token so role-aware navigation doesn't need a network round-trip on
	// every app start (docs/ROLE_MANAGEMENT_ANALYSIS.md §7). Backfilled by AuthRepositoryImpl.me()
	// for sessions that were logged in before this field existed.
	val role: Flow<String?> = dataStore.data.map { it[roleKey] }

	suspend fun currentToken(): String? = token.first()

	suspend fun save(token: String) {
		dataStore.edit { it[tokenKey] = token }
	}

	suspend fun saveRole(role: String) {
		dataStore.edit { it[roleKey] = role }
	}

	suspend fun clear() {
		dataStore.edit {
			it.remove(tokenKey)
			it.remove(roleKey)
		}
	}
}
