package com.jibin.stockmate.config

import com.jibin.stockmate.domain.Role
import com.jibin.stockmate.domain.User
import com.jibin.stockmate.repository.UserRepository
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.boot.ApplicationArguments
import org.springframework.boot.ApplicationRunner
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Component

// v1 has no registration endpoint (§5.1 of docs/PROJECT_ARCHITECTURE.md) — users are seeded
// directly. This creates exactly one ADMIN account on first boot so there's always a way to log in.
@Component
class AdminUserSeeder(
	private val userRepository: UserRepository,
	private val passwordEncoder: PasswordEncoder,
	@param:Value("\${stockmate.admin.email}") private val adminEmail: String,
	@param:Value("\${stockmate.admin.password}") private val adminPassword: String,
	@param:Value("\${stockmate.admin.name}") private val adminName: String
) : ApplicationRunner {

	private val log = LoggerFactory.getLogger(AdminUserSeeder::class.java)

	override fun run(args: ApplicationArguments) {
		if (userRepository.existsByEmail(adminEmail)) return
		userRepository.save(
			User(
				name = adminName,
				email = adminEmail,
				passwordHash = passwordEncoder.encode(adminPassword),
				role = Role.ADMIN
			)
		)
		log.info("Seeded default admin user: {}", adminEmail)
	}
}
