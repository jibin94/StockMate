package com.jibin.stockmate.domain

import org.springframework.data.annotation.CreatedDate
import org.springframework.data.annotation.Id
import org.springframework.data.annotation.LastModifiedDate
import org.springframework.data.mongodb.core.index.Indexed
import org.springframework.data.mongodb.core.mapping.Document
import java.time.Instant

@Document(collection = "categories")
data class Category(
	@Id
	val id: String? = null,
	@Indexed(unique = true)
	val name: String,
	val description: String? = null,
	@CreatedDate
	val createdAt: Instant? = null,
	@LastModifiedDate
	val updatedAt: Instant? = null
)
