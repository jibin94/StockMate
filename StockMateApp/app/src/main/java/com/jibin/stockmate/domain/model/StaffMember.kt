package com.jibin.stockmate.domain.model

// Distinct from `User` (the logged-in session's own identity) — this represents a row in the
// Admin's Staff Management list. Always role=STAFF; the backend never returns ADMIN accounts
// through this API (docs/ROLE_MANAGEMENT_ANALYSIS.md §7).
data class StaffMember(
	val id: String,
	val name: String,
	val email: String,
	val status: UserStatus
)
