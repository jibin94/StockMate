package com.jibin.stockmate.exception

// Thrown by services when a request can't be fulfilled for a business reason; caught once by
// GlobalExceptionHandler and turned into the standard error envelope with the right HTTP status.
open class ApiException(
	val errorCode: ErrorCode,
	message: String,
	val fieldErrors: Map<String, String>? = null
) : RuntimeException(message)

class NotFoundException(errorCode: ErrorCode, message: String) : ApiException(errorCode, message)

class ConflictException(errorCode: ErrorCode, message: String) : ApiException(errorCode, message)

class ValidationException(message: String, fieldErrors: Map<String, String>? = null) :
	ApiException(ErrorCode.VALIDATION_ERROR, message, fieldErrors)
