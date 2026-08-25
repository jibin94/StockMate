package com.jibin.stockmate.repository

import com.jibin.stockmate.domain.Role
import com.jibin.stockmate.domain.User
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.mongodb.repository.MongoRepository

interface UserRepository : MongoRepository<User, String> {
	fun findByEmail(email: String): User?
	fun existsByEmail(email: String): Boolean
	fun findAllByRole(role: Role, pageable: Pageable): Page<User>
	fun countByRole(role: Role): Long
}
