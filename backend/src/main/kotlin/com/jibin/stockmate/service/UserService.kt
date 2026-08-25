package com.jibin.stockmate.service

import com.jibin.stockmate.domain.Role
import com.jibin.stockmate.domain.User
import com.jibin.stockmate.domain.UserStatus
import com.jibin.stockmate.dto.auth.UserResponse
import com.jibin.stockmate.dto.user.CreateUserRequest
import com.jibin.stockmate.dto.user.UpdateUserRequest
import com.jibin.stockmate.dto.user.UpdateUserStatusRequest
import com.jibin.stockmate.exception.ConflictException
import com.jibin.stockmate.exception.ErrorCode
import com.jibin.stockmate.exception.NotFoundException
import com.jibin.stockmate.repository.UserRepository
import com.jibin.stockmate.web.PagedResponse
import org.springframework.data.domain.Pageable
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service

// Staff management only — this never lists/creates/edits ADMIN accounts (docs/
// ROLE_MANAGEMENT_ANALYSIS.md §7). There's exactly one path to an ADMIN account: AdminUserSeeder.
@Service
class UserService(
	private val userRepository: UserRepository,
	private val passwordEncoder: PasswordEncoder
) {

	fun list(pageable: Pageable): PagedResponse<UserResponse> =
		PagedResponse.of(userRepository.findAllByRole(Role.STAFF, pageable)) { it.toResponse() }

	fun get(id: String): UserResponse = findStaffOrThrow(id).toResponse()

	fun create(request: CreateUserRequest): UserResponse {
		val email = request.email.trim()
		if (userRepository.existsByEmail(email)) {
			throw ConflictException(ErrorCode.DUPLICATE_EMAIL, "A user with email '$email' already exists.")
		}
		val saved = userRepository.save(
			User(
				name = request.name.trim(),
				email = email,
				passwordHash = passwordEncoder.encode(request.password),
				role = Role.STAFF,
				status = UserStatus.ACTIVE
			)
		)
		return saved.toResponse()
	}

	fun update(id: String, request: UpdateUserRequest): UserResponse {
		val existing = findStaffOrThrow(id)
		val email = request.email.trim()
		val duplicate = userRepository.findByEmail(email)
		if (duplicate != null && duplicate.id != id) {
			throw ConflictException(ErrorCode.DUPLICATE_EMAIL, "A user with email '$email' already exists.")
		}
		val passwordHash = request.newPassword?.let { passwordEncoder.encode(it) } ?: existing.passwordHash
		val saved = userRepository.save(
			existing.copy(name = request.name.trim(), email = email, passwordHash = passwordHash)
		)
		return saved.toResponse()
	}

	fun updateStatus(id: String, request: UpdateUserStatusRequest): UserResponse {
		val existing = findStaffOrThrow(id)
		val saved = userRepository.save(existing.copy(status = request.status))
		return saved.toResponse()
	}

	// Scoped to role=STAFF so this can never be used to look up/modify the ADMIN account by id.
	private fun findStaffOrThrow(id: String): User {
		val user = userRepository.findById(id).orElseThrow {
			NotFoundException(ErrorCode.USER_NOT_FOUND, "User not found.")
		}
		if (user.role != Role.STAFF) {
			throw NotFoundException(ErrorCode.USER_NOT_FOUND, "User not found.")
		}
		return user
	}
}

// toResponse() is declared once, in AuthService.kt (same package) — reused here rather than
// redeclared to avoid a conflicting-overloads error.
