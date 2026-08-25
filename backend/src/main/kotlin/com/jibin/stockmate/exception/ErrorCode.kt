package com.jibin.stockmate.exception

import org.springframework.http.HttpStatus

// Matches the error code table in §12.3 of docs/PROJECT_ARCHITECTURE.md exactly.
enum class ErrorCode(val status: HttpStatus) {
	UNAUTHORIZED(HttpStatus.UNAUTHORIZED),
	FORBIDDEN(HttpStatus.FORBIDDEN),
	VALIDATION_ERROR(HttpStatus.UNPROCESSABLE_ENTITY),
	PRODUCT_NOT_FOUND(HttpStatus.NOT_FOUND),
	CATEGORY_NOT_FOUND(HttpStatus.NOT_FOUND),
	TRANSACTION_NOT_FOUND(HttpStatus.NOT_FOUND),
	USER_NOT_FOUND(HttpStatus.NOT_FOUND),
	INSUFFICIENT_STOCK(HttpStatus.CONFLICT),
	DUPLICATE_SKU(HttpStatus.CONFLICT),
	DUPLICATE_CATEGORY(HttpStatus.CONFLICT),
	DUPLICATE_EMAIL(HttpStatus.CONFLICT),
	CATEGORY_IN_USE(HttpStatus.CONFLICT),
	INTERNAL_SERVER_ERROR(HttpStatus.INTERNAL_SERVER_ERROR)
}
