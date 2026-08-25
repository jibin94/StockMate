package com.jibin.stockmate.domain.repository

import com.jibin.stockmate.domain.model.StaffMember
import com.jibin.stockmate.domain.model.UserStatus
import com.jibin.stockmate.utils.ApiResult

interface StaffRepository {
	suspend fun listStaff(): ApiResult<List<StaffMember>>

	suspend fun getStaff(id: String): ApiResult<StaffMember>

	suspend fun createStaff(name: String, email: String, password: String): ApiResult<StaffMember>

	// newPassword null leaves the password unchanged (docs/ROLE_MANAGEMENT_ANALYSIS.md decision #3).
	suspend fun updateStaff(id: String, name: String, email: String, newPassword: String?): ApiResult<StaffMember>

	suspend fun updateStaffStatus(id: String, status: UserStatus): ApiResult<StaffMember>
}
