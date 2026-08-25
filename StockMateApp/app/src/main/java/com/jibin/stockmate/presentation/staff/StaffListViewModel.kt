package com.jibin.stockmate.presentation.staff

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jibin.stockmate.domain.model.StaffMember
import com.jibin.stockmate.domain.model.UserStatus
import com.jibin.stockmate.domain.repository.StaffRepository
import com.jibin.stockmate.utils.ApiResult
import com.jibin.stockmate.utils.toDisplayMessage
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class StaffListViewModel @Inject constructor(
	private val staffRepository: StaffRepository
) : ViewModel() {

	private val _uiState = MutableStateFlow(StaffListUiState())
	val uiState: StateFlow<StaffListUiState> = _uiState.asStateFlow()

	init {
		load()
	}

	fun load() {
		viewModelScope.launch {
			_uiState.update { it.copy(isLoading = true, errorMessage = null) }
			when (val result = staffRepository.listStaff()) {
				is ApiResult.Success -> _uiState.update { it.copy(isLoading = false, staff = result.data) }
				is ApiResult.Error -> _uiState.update {
					it.copy(isLoading = false, errorMessage = result.error.toDisplayMessage())
				}
			}
		}
	}

	fun toggleStatus(member: StaffMember) {
		val newStatus = if (member.status == UserStatus.ACTIVE) UserStatus.INACTIVE else UserStatus.ACTIVE
		viewModelScope.launch {
			// statusChangeInProgressId (not a generic isLoading flag) so only the row being toggled
			// shows a spinner — other rows stay interactive while this call is in flight.
			_uiState.update { it.copy(statusChangeInProgressId = member.id) }
			when (val result = staffRepository.updateStaffStatus(member.id, newStatus)) {
				is ApiResult.Success -> _uiState.update { state ->
					state.copy(
						statusChangeInProgressId = null,
						// Patch just this member from the response instead of a full reload —
						// cheaper and avoids resetting scroll position.
						staff = state.staff.map { if (it.id == member.id) result.data else it }
					)
				}
				is ApiResult.Error -> _uiState.update {
					it.copy(statusChangeInProgressId = null, errorMessage = result.error.toDisplayMessage())
				}
			}
		}
	}
}
