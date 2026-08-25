package com.jibin.stockmate.presentation.root

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jibin.stockmate.domain.model.UserRole
import com.jibin.stockmate.domain.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RootViewModel @Inject constructor(
	private val authRepository: AuthRepository
) : ViewModel() {

	// null = still reading the persisted token (§9.2 of docs/PROJECT_ARCHITECTURE.md); the UI
	// shows a brief loading state until this resolves to a definite true/false.
	val isLoggedIn: StateFlow<Boolean?> = authRepository.isLoggedIn
		.map<Boolean, Boolean?> { it }
		.stateIn(viewModelScope, SharingStarted.Eagerly, null)

	// Cached role, used to decide which bottom-nav items/screens to show (docs/
	// ROLE_MANAGEMENT_ANALYSIS.md §7) — the backend remains the actual security boundary; this is
	// UX only. Null briefly on first-ever login before login() finishes, or for a session that
	// predates this field until the me() call below backfills it.
	val role: StateFlow<UserRole?> = authRepository.currentRole
		.stateIn(viewModelScope, SharingStarted.Eagerly, null)

	init {
		viewModelScope.launch {
			authRepository.isLoggedIn.collect { loggedIn ->
				if (loggedIn) authRepository.me()
			}
		}
	}
}
