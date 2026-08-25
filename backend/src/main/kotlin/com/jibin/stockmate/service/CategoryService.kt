package com.jibin.stockmate.service

import com.jibin.stockmate.domain.Category
import com.jibin.stockmate.dto.category.CategoryRequest
import com.jibin.stockmate.dto.category.CategoryResponse
import com.jibin.stockmate.exception.ConflictException
import com.jibin.stockmate.exception.ErrorCode
import com.jibin.stockmate.exception.NotFoundException
import com.jibin.stockmate.repository.CategoryRepository
import com.jibin.stockmate.repository.ProductRepository
import com.jibin.stockmate.web.PagedResponse
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service

@Service
class CategoryService(
	private val categoryRepository: CategoryRepository,
	private val productRepository: ProductRepository
) {

	fun list(pageable: Pageable): PagedResponse<CategoryResponse> =
		PagedResponse.of(categoryRepository.findAll(pageable)) { it.toResponse() }

	fun get(id: String): CategoryResponse = findOrThrow(id).toResponse()

	fun create(request: CategoryRequest): CategoryResponse {
		val name = request.name.trim()
		if (categoryRepository.existsByNameIgnoreCase(name)) {
			throw ConflictException(ErrorCode.DUPLICATE_CATEGORY, "A category named '$name' already exists.")
		}
		val saved = categoryRepository.save(Category(name = name, description = request.description?.trim()))
		return saved.toResponse()
	}

	fun update(id: String, request: CategoryRequest): CategoryResponse {
		val existing = findOrThrow(id)
		val name = request.name.trim()
		val duplicate = categoryRepository.findByNameIgnoreCase(name)
		if (duplicate != null && duplicate.id != id) {
			throw ConflictException(ErrorCode.DUPLICATE_CATEGORY, "A category named '$name' already exists.")
		}
		val saved = categoryRepository.save(existing.copy(name = name, description = request.description?.trim()))
		return saved.toResponse()
	}

	fun delete(id: String) {
		val existing = findOrThrow(id)
		if (productRepository.existsByCategoryId(existing.id!!)) {
			throw ConflictException(ErrorCode.CATEGORY_IN_USE, "This category is still assigned to one or more products.")
		}
		categoryRepository.deleteById(id)
	}

	private fun findOrThrow(id: String): Category =
		categoryRepository.findById(id).orElseThrow {
			NotFoundException(ErrorCode.CATEGORY_NOT_FOUND, "Category not found.")
		}
}

private fun Category.toResponse() = CategoryResponse(
	id = id!!,
	name = name,
	description = description,
	createdAt = createdAt,
	updatedAt = updatedAt
)
