package com.jibin.stockmate.presentation.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jibin.stockmate.domain.repository.AuthRepository
import com.jibin.stockmate.utils.ApiResult
import com.jibin.stockmate.utils.toDisplayMessage
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
	private val authRepository: AuthRepository
) : ViewModel() {

	private val _uiState = MutableStateFlow(ProfileUiState())
	val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

	// SharedFlow, not StateFlow — this is a one-shot nav event, so it shouldn't replay to a new
	// collector after config change and re-trigger navigation.
	private val _loggedOut = MutableSharedFlow<Unit>()
	val loggedOut: SharedFlow<Unit> = _loggedOut.asSharedFlow()

	init {
		load()
	}

	fun load() {
		viewModelScope.launch {
			_uiState.update { it.copy(isLoading = true, errorMessage = null) }
			when (val result = authRepository.me()) {
				is ApiResult.Success -> _uiState.update { it.copy(isLoading = false, user = result.data) }
				is ApiResult.Error -> _uiState.update {
					it.copy(isLoading = false, errorMessage = result.error.toDisplayMessage())
				}
			}
		}
	}

	fun askLogout() = _uiState.update { it.copy(logoutConfirmOpen = true) }

	fun cancelLogout() = _uiState.update { it.copy(logoutConfirmOpen = false) }

	fun confirmLogout() {
		viewModelScope.launch {
			// authRepository.logout() clears the local token/role (DataStore) even if the server-side
			// logout call fails/times out — we always want the device to forget the session.
			authRepository.logout()
			_uiState.update { it.copy(logoutConfirmOpen = false) }
			_loggedOut.emit(Unit)
		}
	}
}
