package com.jibin.stockmate.presentation.staff

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jibin.stockmate.domain.repository.StaffRepository
import com.jibin.stockmate.utils.ApiError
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
class StaffFormViewModel @Inject constructor(
	private val staffRepository: StaffRepository,
	savedStateHandle: SavedStateHandle
) : ViewModel() {

	private val staffId: String? = savedStateHandle["staffId"]
	private val mode = if (staffId != null) StaffFormMode.EDIT else StaffFormMode.ADD

	private val _uiState = MutableStateFlow(StaffFormUiState(mode = mode, isLoading = mode == StaffFormMode.EDIT))
	val uiState: StateFlow<StaffFormUiState> = _uiState.asStateFlow()

	// SharedFlow, not StateFlow — one-shot nav-back event, shouldn't replay after config change.
	private val _saved = MutableSharedFlow<Unit>()
	val saved: SharedFlow<Unit> = _saved.asSharedFlow()

	init {
		if (staffId != null) load(staffId)
	}

	private fun load(id: String) {
		viewModelScope.launch {
			_uiState.update { it.copy(isLoading = true, errorMessage = null) }
			when (val result = staffRepository.getStaff(id)) {
				is ApiResult.Success -> _uiState.update {
					it.copy(isLoading = false, name = result.data.name, email = result.data.email)
				}
				is ApiResult.Error -> _uiState.update {
					it.copy(isLoading = false, errorMessage = result.error.toDisplayMessage())
				}
			}
		}
	}

	fun onNameChange(value: String) = _uiState.update { it.copy(name = value, fieldErrors = it.fieldErrors - "name") }
	fun onEmailChange(value: String) = _uiState.update { it.copy(email = value, fieldErrors = it.fieldErrors - "email") }
	fun onPasswordChange(value: String) = _uiState.update { it.copy(password = value, fieldErrors = it.fieldErrors - "password") }
	fun onConfirmPasswordChange(value: String) =
		_uiState.update { it.copy(confirmPassword = value, fieldErrors = it.fieldErrors - "confirmPassword") }

	fun save() {
		val state = _uiState.value
		val fieldErrors = buildMap {
			if (state.name.isBlank()) put("name", "Name is required.")
			if (state.email.isBlank()) put("email", "Email is required.")
			// Password required on create; optional on edit (blank = leave unchanged, docs/
			// ROLE_MANAGEMENT_ANALYSIS.md decision #3).
			val passwordProvided = state.password.isNotEmpty()
			if (state.mode == StaffFormMode.ADD && !passwordProvided) {
				put("password", "Password is required.")
			} else if (passwordProvided && state.password.length < 4) {
				put("password", "Password must be at least 4 characters.")
			}
			if (passwordProvided && state.password != state.confirmPassword) {
				put("confirmPassword", "Passwords don't match.")
			}
		}
		if (fieldErrors.isNotEmpty()) {
			_uiState.update { it.copy(fieldErrors = fieldErrors) }
			return
		}

		viewModelScope.launch {
			_uiState.update { it.copy(isSaving = true, errorMessage = null, fieldErrors = emptyMap()) }
			val name = state.name.trim()
			val email = state.email.trim()
			val result = if (state.mode == StaffFormMode.EDIT && staffId != null) {
				staffRepository.updateStaff(staffId, name, email, state.password.takeIf { it.isNotBlank() })
			} else {
				staffRepository.createStaff(name, email, state.password)
			}
			when (result) {
				is ApiResult.Success -> _saved.emit(Unit)
				is ApiResult.Error -> {
					val error = result.error
					// Server doesn't send DUPLICATE_EMAIL as a field error, so map it to the email
					// field manually to get the same inline-under-the-field treatment as validation errors.
					val duplicateEmailError = if ((error as? ApiError.Http)?.errorCode == "DUPLICATE_EMAIL") {
						mapOf("email" to error.message)
					} else null
					val resolvedFieldErrors = (error as? ApiError.Http)?.fieldErrors ?: duplicateEmailError ?: emptyMap()
					_uiState.update {
						it.copy(
							isSaving = false,
							fieldErrors = resolvedFieldErrors,
							errorMessage = if (resolvedFieldErrors.isEmpty()) error.toDisplayMessage() else null
						)
					}
				}
			}
		}
	}
}
