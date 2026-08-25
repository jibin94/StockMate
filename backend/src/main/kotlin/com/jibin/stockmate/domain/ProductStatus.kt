package com.jibin.stockmate.domain

// Computed at read time only — never stored on the Product document (§5.3/§7.3 of
// docs/PROJECT_ARCHITECTURE.md) — so it can never drift out of sync with quantity/minimumStock.
enum class ProductStatus { IN_STOCK, LOW_STOCK, OUT_OF_STOCK }

fun Product.computeStatus(): ProductStatus = when {
	quantity <= 0 -> ProductStatus.OUT_OF_STOCK
	quantity <= minimumStock -> ProductStatus.LOW_STOCK
	else -> ProductStatus.IN_STOCK
}
