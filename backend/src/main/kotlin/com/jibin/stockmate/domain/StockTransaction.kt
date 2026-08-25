package com.jibin.stockmate.domain

import org.springframework.data.annotation.CreatedDate
import org.springframework.data.annotation.Id
import org.springframework.data.mongodb.core.index.CompoundIndex
import org.springframework.data.mongodb.core.index.Indexed
import org.springframework.data.mongodb.core.index.IndexDirection
import org.springframework.data.mongodb.core.mapping.Document
import java.time.Instant

enum class TransactionType { STOCK_IN, STOCK_OUT }

// STOCK_IN reasons: PURCHASE, RETURN_FROM_CUSTOMER, STOCK_CORRECTION
// STOCK_OUT reasons: SALE, DAMAGED, EXPIRED, STOCK_CORRECTION
// One shared enum (matches the prototype's per-type reason dropdown, §7.4 of the architecture doc);
// StockService validates a reason is legal for the given type.
enum class StockReason { PURCHASE, RETURN_FROM_CUSTOMER, STOCK_CORRECTION, SALE, DAMAGED, EXPIRED }

// Append-only audit log — never updated or deleted via the API (§5.4 of the architecture doc).
@Document(collection = "stock_transactions")
@CompoundIndex(name = "product_created_idx", def = "{'productId': 1, 'createdAt': -1}")
data class StockTransaction(
	@Id
	val id: String? = null,
	@Indexed
	val productId: String,
	val type: TransactionType,
	val quantity: Int,
	val previousStock: Int,
	val newStock: Int,
	val reason: StockReason,
	val notes: String? = null,
	@Indexed(direction = IndexDirection.DESCENDING)
	@CreatedDate
	val createdAt: Instant? = null,
	val createdBy: String
)
