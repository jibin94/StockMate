package com.jibin.stockmate.presentation.login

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
class LoginViewModel @Inject constructor(
	private val authRepository: AuthRepository
) : ViewModel() {

	private val _uiState = MutableStateFlow(LoginUiState())
	val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

	private val _loginSucceeded = MutableSharedFlow<Unit>()
	val loginSucceeded: SharedFlow<Unit> = _loginSucceeded.asSharedFlow()

	fun onEmailChange(value: String) {
		_uiState.update { it.copy(email = value, errorMessage = null) }
	}

	fun onPasswordChange(value: String) {
		_uiState.update { it.copy(password = value, errorMessage = null) }
	}

	fun onTogglePasswordVisibility() {
		_uiState.update { it.copy(passwordVisible = !it.passwordVisible) }
	}

	fun login() {
		val state = _uiState.value
		if (state.email.isBlank() || state.password.isBlank()) {
			_uiState.update { it.copy(errorMessage = "Enter your email and password.") }
			return
		}
		viewModelScope.launch {
			_uiState.update { it.copy(isLoading = true, errorMessage = null) }
			when (val result = authRepository.login(state.email.trim(), state.password)) {
				is ApiResult.Success -> {
					_uiState.update { it.copy(isLoading = false) }
					_loginSucceeded.emit(Unit)
				}
				is ApiResult.Error -> _uiState.update {
					it.copy(isLoading = false, errorMessage = result.error.toDisplayMessage())
				}
			}
		}
	}
}
