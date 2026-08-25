package com.jibin.stockmate.repository

import com.jibin.stockmate.domain.Product
import org.springframework.data.mongodb.repository.MongoRepository

// Dynamic search/filter/pagination (name/SKU search, category + status filters) is built with
// MongoTemplate/Criteria in ProductService, not as repository query methods — the combination of
// optional filters doesn't map cleanly onto derived query methods. This interface only covers the
// lookups needed for validation (SKU/category uniqueness checks).
interface ProductRepository : MongoRepository<Product, String> {
	fun existsBySkuIgnoreCase(sku: String): Boolean
	fun findBySkuIgnoreCase(sku: String): Product?
	fun existsByCategoryId(categoryId: String): Boolean
}
