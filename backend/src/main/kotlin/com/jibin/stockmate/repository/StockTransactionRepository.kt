package com.jibin.stockmate.repository

import com.jibin.stockmate.domain.StockTransaction
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.mongodb.repository.MongoRepository
import java.time.Instant

interface StockTransactionRepository : MongoRepository<StockTransaction, String> {
	fun findAllByOrderByCreatedAtDesc(pageable: Pageable): Page<StockTransaction>
	fun countByCreatedAtGreaterThanEqual(threshold: Instant): Long
}
