package com.jibin.stockmate.data.repository

import com.jibin.stockmate.data.remote.api.UserApi
import com.jibin.stockmate.data.remote.dto.ApiEnvelopeDto
import com.jibin.stockmate.data.remote.dto.user.CreateUserRequestDto
import com.jibin.stockmate.data.remote.dto.user.UpdateUserRequestDto
import com.jibin.stockmate.data.remote.dto.user.UpdateUserStatusRequestDto
import com.jibin.stockmate.data.remote.dto.user.UserResponseDto
import com.jibin.stockmate.domain.model.StaffMember
import com.jibin.stockmate.domain.model.UserStatus
import com.jibin.stockmate.domain.repository.StaffRepository
import com.jibin.stockmate.utils.ApiError
import com.jibin.stockmate.utils.ApiResult
import com.jibin.stockmate.utils.safeApiCall
import kotlinx.serialization.json.Json
import javax.inject.Inject

class StaffRepositoryImpl @Inject constructor(
	private val userApi: UserApi,
	private val json: Json
) : StaffRepository {

	override suspend fun listStaff(): ApiResult<List<StaffMember>> {
		val result = safeApiCall(json) { userApi.listUsers() }
		return when (result) {
			is ApiResult.Success -> ApiResult.Success(result.data.data.map { it.toDomain() })
			is ApiResult.Error -> result
		}
	}

	override suspend fun getStaff(id: String): ApiResult<StaffMember> =
		mapSingle(safeApiCall(json) { userApi.getUser(id) })

	override suspend fun createStaff(name: String, email: String, password: String): ApiResult<StaffMember> =
		mapSingle(safeApiCall(json) { userApi.createUser(CreateUserRequestDto(name, email, password)) })

	override suspend fun updateStaff(id: String, name: String, email: String, newPassword: String?): ApiResult<StaffMember> =
		mapSingle(safeApiCall(json) { userApi.updateUser(id, UpdateUserRequestDto(name, email, newPassword)) })

	override suspend fun updateStaffStatus(id: String, status: UserStatus): ApiResult<StaffMember> =
		mapSingle(safeApiCall(json) { userApi.updateUserStatus(id, UpdateUserStatusRequestDto(status.name)) })

	private fun mapSingle(result: ApiResult<ApiEnvelopeDto<UserResponseDto>>): ApiResult<StaffMember> =
		when (result) {
			is ApiResult.Success -> {
				val body = result.data.data
				if (body == null) ApiResult.Error(ApiError.Unknown) else ApiResult.Success(body.toDomain())
			}
			is ApiResult.Error -> result
		}
}

private fun UserResponseDto.toDomain() = StaffMember(id = id, name = name, email = email, status = UserStatus.valueOf(status))
