package com.jibin.stockmate.repository

import com.jibin.stockmate.domain.Category
import org.springframework.data.mongodb.repository.MongoRepository

interface CategoryRepository : MongoRepository<Category, String> {
	fun existsByNameIgnoreCase(name: String): Boolean
	fun findByNameIgnoreCase(name: String): Category?
}
