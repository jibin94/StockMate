package com.jibin.stockmate.domain

import org.springframework.data.annotation.CreatedDate
import org.springframework.data.annotation.Id
import org.springframework.data.annotation.LastModifiedDate
import org.springframework.data.mongodb.core.index.Indexed
import org.springframework.data.mongodb.core.mapping.Document
import java.time.Instant

enum class Role { ADMIN, STAFF }

// Defaulted to ACTIVE (rather than a nullable/required field) so documents written before this
// field existed deserialize as ACTIVE automatically — no migration script needed, and the
// already-seeded admin account keeps working unmodified (docs/ROLE_MANAGEMENT_ANALYSIS.md §8).
enum class UserStatus { ACTIVE, INACTIVE }

@Document(collection = "users")
data class User(
	@Id
	val id: String? = null,
	val name: String,
	@Indexed(unique = true)
	val email: String,
	val passwordHash: String,
	val role: Role,
	val status: UserStatus = UserStatus.ACTIVE,
	@CreatedDate
	val createdAt: Instant? = null,
	@LastModifiedDate
	val updatedAt: Instant? = null
)
