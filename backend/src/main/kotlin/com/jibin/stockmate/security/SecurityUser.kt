package com.jibin.stockmate.security

import com.jibin.stockmate.domain.User
import com.jibin.stockmate.domain.UserStatus
import org.springframework.security.core.GrantedAuthority
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.core.userdetails.UserDetails

class SecurityUser(val user: User) : UserDetails {
	override fun getAuthorities(): Collection<GrantedAuthority> =
		listOf(SimpleGrantedAuthority("ROLE_${user.role.name}"))

	override fun getPassword(): String = user.passwordHash
	override fun getUsername(): String = user.email
	override fun isAccountNonExpired(): Boolean = true
	override fun isAccountNonLocked(): Boolean = true
	override fun isCredentialsNonExpired(): Boolean = true
	// Checked both at login (AuthenticationManager) and on every request
	// (JwtAuthenticationFilter re-loads the user) — a disabled account is rejected immediately,
	// not just on its next login (docs/ROLE_MANAGEMENT_ANALYSIS.md decision #2).
	override fun isEnabled(): Boolean = user.status == UserStatus.ACTIVE
}
