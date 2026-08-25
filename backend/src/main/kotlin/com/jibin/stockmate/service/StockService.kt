package com.jibin.stockmate.service

import com.jibin.stockmate.domain.Product
import com.jibin.stockmate.domain.StockReason
import com.jibin.stockmate.domain.StockTransaction
import com.jibin.stockmate.domain.TransactionType
import com.jibin.stockmate.dto.stock.CreateStockTransactionRequest
import com.jibin.stockmate.dto.stock.StockTransactionResponse
import com.jibin.stockmate.exception.ConflictException
import com.jibin.stockmate.exception.ErrorCode
import com.jibin.stockmate.exception.NotFoundException
import com.jibin.stockmate.exception.ValidationException
import com.jibin.stockmate.repository.ProductRepository
import com.jibin.stockmate.repository.StockTransactionRepository
import com.jibin.stockmate.repository.UserRepository
import com.jibin.stockmate.web.PagedResponse
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.Pageable
import org.springframework.data.mongodb.core.FindAndModifyOptions
import org.springframework.data.mongodb.core.MongoTemplate
import org.springframework.data.mongodb.core.query.Criteria
import org.springframework.data.mongodb.core.query.Query
import org.springframework.data.mongodb.core.query.Update
import org.springframework.stereotype.Service
import java.util.regex.Pattern

@Service
class StockService(
	private val mongoTemplate: MongoTemplate,
	private val productRepository: ProductRepository,
	private val stockTransactionRepository: StockTransactionRepository,
	private val userRepository: UserRepository
) {

	private val reasonsByType = mapOf(
		TransactionType.STOCK_IN to setOf(StockReason.PURCHASE, StockReason.RETURN_FROM_CUSTOMER, StockReason.STOCK_CORRECTION),
		TransactionType.STOCK_OUT to setOf(StockReason.SALE, StockReason.DAMAGED, StockReason.EXPIRED, StockReason.STOCK_CORRECTION)
	)

	// Stock mutation is done with a single atomic findAndModify (quantity += delta, guarded by
	// "quantity >= requested amount" for STOCK_OUT) rather than a MongoDB multi-document
	// transaction. This is the corrected design from §7.5 of docs/PROJECT_ARCHITECTURE.md: it
	// gives the same race-safety (two concurrent stock-outs can't both succeed and oversell) but
	// works against a plain standalone MongoDB — multi-document transactions require a replica
	// set, which is unnecessary operational overhead for this project's scale.
	fun record(request: CreateStockTransactionRequest, performedBy: String): StockTransactionResponse {
		val validReasons = reasonsByType.getValue(request.type)
		if (request.reason !in validReasons) {
			throw ValidationException(
				"'${request.reason}' is not a valid reason for ${request.type}.",
				mapOf("reason" to "Choose a reason that matches the transaction type.")
			)
		}

		val product = productRepository.findById(request.productId).orElseThrow {
			NotFoundException(ErrorCode.PRODUCT_NOT_FOUND, "Product not found.")
		}

		val delta = if (request.type == TransactionType.STOCK_IN) request.quantity else -request.quantity
		val query = Query.query(Criteria.where("_id").`is`(request.productId))
		if (request.type == TransactionType.STOCK_OUT) {
			query.addCriteria(Criteria.where("quantity").gte(request.quantity))
		}
		val update = Update().inc("quantity", delta).currentDate("updatedAt")
		val updatedProduct = mongoTemplate.findAndModify(
			query, update, FindAndModifyOptions.options().returnNew(true), Product::class.java
		) ?: throw ConflictException(
			ErrorCode.INSUFFICIENT_STOCK,
			"Only ${product.quantity} units of ${product.name} are available."
		)

		val previousStock = updatedProduct.quantity - delta
		val transaction = stockTransactionRepository.save(
			StockTransaction(
				productId = updatedProduct.id!!,
				type = request.type,
				quantity = request.quantity,
				previousStock = previousStock,
				newStock = updatedProduct.quantity,
				reason = request.reason,
				notes = request.notes?.trim(),
				createdBy = performedBy
			)
		)
		return toResponse(transaction)
	}

	fun list(productId: String?, type: TransactionType?, search: String?, pageable: Pageable): PagedResponse<StockTransactionResponse> {
		val criteria = mutableListOf<Criteria>()
		if (!productId.isNullOrBlank()) criteria += Criteria.where("productId").`is`(productId)
		if (type != null) criteria += Criteria.where("type").`is`(type)
		if (!search.isNullOrBlank()) {
			val matchingProductIds = mongoTemplate.find(
				Query.query(Criteria.where("name").regex(Pattern.quote(search.trim()), "i")),
				Product::class.java
			).mapNotNull { it.id }
			criteria += Criteria.where("productId").`in`(matchingProductIds)
		}

		val query = if (criteria.isEmpty()) Query() else Query.query(Criteria().andOperator(*criteria.toTypedArray()))
		val total = mongoTemplate.count(query, StockTransaction::class.java)
		val content = mongoTemplate.find(query.with(pageable), StockTransaction::class.java)
		val page = PageImpl(content, pageable, total)

		return PagedResponse(
			data = toResponses(page.content),
			page = page.number,
			size = page.size,
			totalElements = page.totalElements,
			totalPages = page.totalPages
		)
	}

	fun get(id: String): StockTransactionResponse {
		val transaction = stockTransactionRepository.findById(id).orElseThrow {
			NotFoundException(ErrorCode.TRANSACTION_NOT_FOUND, "Transaction not found.")
		}
		return toResponse(transaction)
	}

	fun toResponse(transaction: StockTransaction): StockTransactionResponse = toResponses(listOf(transaction)).first()

	fun toResponses(transactions: List<StockTransaction>): List<StockTransactionResponse> {
		val productIds = transactions.map { it.productId }.distinct()
		val userIds = transactions.map { it.createdBy }.distinct()
		val productNames = productRepository.findAllById(productIds).associate { it.id!! to it.name }
		val userNames = userRepository.findAllById(userIds).associate { it.id!! to it.name }

		return transactions.map { t ->
			StockTransactionResponse(
				id = t.id!!,
				productId = t.productId,
				productName = productNames[t.productId] ?: "Deleted product",
				type = t.type.name,
				quantity = t.quantity,
				previousStock = t.previousStock,
				newStock = t.newStock,
				reason = t.reason.name,
				notes = t.notes,
				createdAt = t.createdAt,
				createdByName = userNames[t.createdBy] ?: "Unknown"
			)
		}
	}
}
