package com.jibin.stockmate.domain

import org.springframework.data.annotation.CreatedDate
import org.springframework.data.annotation.Id
import org.springframework.data.annotation.LastModifiedDate
import org.springframework.data.mongodb.core.index.Indexed
import org.springframework.data.mongodb.core.index.TextIndexed
import org.springframework.data.mongodb.core.mapping.Document
import java.time.Instant

// Stock level ("quantity") is mutated only through StockService (§7 of the architecture doc) —
// never edited directly by ProductService — so every change to it is backed by a stock_transactions record.
@Document(collection = "products")
data class Product(
	@Id
	val id: String? = null,
	@TextIndexed
	val name: String,
	@Indexed(unique = true)
	val sku: String,
	@Indexed
	val categoryId: String,
	val price: Double,
	val quantity: Int = 0,
	val minimumStock: Int = 0,
	val description: String? = null,
	val imageUrl: String? = null,
	@CreatedDate
	val createdAt: Instant? = null,
	@LastModifiedDate
	val updatedAt: Instant? = null
)
