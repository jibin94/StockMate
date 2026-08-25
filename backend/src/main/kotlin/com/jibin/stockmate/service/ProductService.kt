package com.jibin.stockmate.service

import com.jibin.stockmate.domain.Product
import com.jibin.stockmate.domain.ProductStatus
import com.jibin.stockmate.domain.computeStatus
import com.jibin.stockmate.dto.product.CreateProductRequest
import com.jibin.stockmate.dto.product.ProductResponse
import com.jibin.stockmate.dto.product.UpdateProductRequest
import com.jibin.stockmate.exception.ConflictException
import com.jibin.stockmate.exception.ErrorCode
import com.jibin.stockmate.exception.NotFoundException
import com.jibin.stockmate.repository.CategoryRepository
import com.jibin.stockmate.repository.ProductRepository
import com.jibin.stockmate.web.PagedResponse
import org.bson.Document
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.Pageable
import org.springframework.data.mongodb.core.MongoTemplate
import org.springframework.data.mongodb.core.query.Criteria
import org.springframework.data.mongodb.core.query.Query
import org.springframework.stereotype.Service
import java.util.regex.Pattern

@Service
class ProductService(
	private val mongoTemplate: MongoTemplate,
	private val productRepository: ProductRepository,
	private val categoryRepository: CategoryRepository
) {

	// Dynamic search/category/status filtering is built with Criteria/MongoTemplate rather than
	// derived repository methods — the combination of optional filters doesn't map cleanly onto
	// query-method names (§6.2 of docs/PROJECT_ARCHITECTURE.md).
	fun list(search: String?, categoryId: String?, status: ProductStatus?, pageable: Pageable): PagedResponse<ProductResponse> {
		val criteria = mutableListOf<Criteria>()

		if (!search.isNullOrBlank()) {
			val pattern = Pattern.quote(search.trim())
			criteria += Criteria().orOperator(
				Criteria.where("name").regex(pattern, "i"),
				Criteria.where("sku").regex(pattern, "i")
			)
		}
		if (!categoryId.isNullOrBlank()) {
			criteria += Criteria.where("categoryId").`is`(categoryId)
		}
		when (status) {
			ProductStatus.IN_STOCK ->
				criteria += Criteria.where("\$expr").`is`(Document("\$gt", listOf("\$quantity", "\$minimumStock")))
			ProductStatus.LOW_STOCK -> {
				criteria += Criteria.where("quantity").gt(0)
				criteria += Criteria.where("\$expr").`is`(Document("\$lte", listOf("\$quantity", "\$minimumStock")))
			}
			ProductStatus.OUT_OF_STOCK -> criteria += Criteria.where("quantity").lte(0)
			null -> {}
		}

		val query = if (criteria.isEmpty()) Query() else Query.query(Criteria().andOperator(*criteria.toTypedArray()))
		val total = mongoTemplate.count(query, Product::class.java)
		val content = mongoTemplate.find(query.with(pageable), Product::class.java)
		val page = PageImpl(content, pageable, total)

		return PagedResponse(
			data = toResponses(page.content),
			page = page.number,
			size = page.size,
			totalElements = page.totalElements,
			totalPages = page.totalPages
		)
	}

	fun get(id: String): ProductResponse = toResponse(findOrThrow(id))

	fun create(request: CreateProductRequest): ProductResponse {
		requireCategoryExists(request.categoryId)
		val sku = request.sku.trim().uppercase()
		if (productRepository.existsBySkuIgnoreCase(sku)) {
			throw ConflictException(ErrorCode.DUPLICATE_SKU, "That SKU is already used by another product.")
		}
		val saved = productRepository.save(
			Product(
				name = request.name.trim(),
				sku = sku,
				categoryId = request.categoryId,
				price = request.price,
				quantity = request.quantity,
				minimumStock = request.minimumStock,
				description = request.description?.trim(),
				imageUrl = request.imageUrl
			)
		)
		return toResponse(saved)
	}

	fun update(id: String, request: UpdateProductRequest): ProductResponse {
		val existing = findOrThrow(id)
		requireCategoryExists(request.categoryId)
		val sku = request.sku.trim().uppercase()
		val duplicate = productRepository.findBySkuIgnoreCase(sku)
		if (duplicate != null && duplicate.id != id) {
			throw ConflictException(ErrorCode.DUPLICATE_SKU, "That SKU is already used by another product.")
		}
		val saved = productRepository.save(
			existing.copy(
				name = request.name.trim(),
				sku = sku,
				categoryId = request.categoryId,
				price = request.price,
				minimumStock = request.minimumStock,
				description = request.description?.trim(),
				imageUrl = request.imageUrl
				// quantity intentionally untouched — see UpdateProductRequest
			)
		)
		return toResponse(saved)
	}

	fun delete(id: String) {
		findOrThrow(id)
		productRepository.deleteById(id)
	}

	fun toResponse(product: Product): ProductResponse = toResponses(listOf(product)).first()

	fun toResponses(products: List<Product>): List<ProductResponse> {
		val categoryNames = categoryNamesOf(products)
		return products.map { p ->
			ProductResponse(
				id = p.id!!,
				name = p.name,
				sku = p.sku,
				categoryId = p.categoryId,
				categoryName = categoryNames[p.categoryId] ?: "Unknown category",
				price = p.price,
				quantity = p.quantity,
				minimumStock = p.minimumStock,
				description = p.description,
				imageUrl = p.imageUrl,
				status = p.computeStatus().name,
				createdAt = p.createdAt,
				updatedAt = p.updatedAt
			)
		}
	}

	private fun categoryNamesOf(products: List<Product>): Map<String, String> {
		val ids = products.map { it.categoryId }.distinct()
		return categoryRepository.findAllById(ids).associate { it.id!! to it.name }
	}

	private fun requireCategoryExists(categoryId: String) {
		if (!categoryRepository.existsById(categoryId)) {
			throw NotFoundException(ErrorCode.CATEGORY_NOT_FOUND, "Category not found.")
		}
	}

	private fun findOrThrow(id: String): Product =
		productRepository.findById(id).orElseThrow {
			NotFoundException(ErrorCode.PRODUCT_NOT_FOUND, "Product not found.")
		}
}
