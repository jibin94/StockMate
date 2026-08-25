package com.jibin.stockmate.exception

import com.jibin.stockmate.web.ApiResponse
import org.slf4j.LoggerFactory
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.http.converter.HttpMessageNotReadableException
import org.springframework.security.access.AccessDeniedException
import org.springframework.security.core.AuthenticationException
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice

// Single place that turns every exception into the {success, message, errorCode} envelope from
// §12.1 of docs/PROJECT_ARCHITECTURE.md, so controllers never build error responses by hand.
// Auth failures/authorization failures raised inside the Spring Security filter chain (before a
// controller runs) are handled separately by SecurityConfig's entry point / access-denied handler,
// which reuse the same ApiResponse.error(...) shape for consistency.
@RestControllerAdvice
class GlobalExceptionHandler {

	private val log = LoggerFactory.getLogger(GlobalExceptionHandler::class.java)

	@ExceptionHandler(ApiException::class)
	fun handleApiException(ex: ApiException): ResponseEntity<ApiResponse<Nothing?>> =
		ResponseEntity.status(ex.errorCode.status)
			.body(ApiResponse.error(ex.message ?: ex.errorCode.name, ex.errorCode.name, ex.fieldErrors))

	@ExceptionHandler(MethodArgumentNotValidException::class)
	fun handleValidation(ex: MethodArgumentNotValidException): ResponseEntity<ApiResponse<Nothing?>> {
		val fieldErrors = ex.bindingResult.fieldErrors
			.associate { it.field to (it.defaultMessage ?: "Invalid value") }
		return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY)
			.body(ApiResponse.error("Validation failed", ErrorCode.VALIDATION_ERROR.name, fieldErrors))
	}

	// Malformed JSON, or a string that doesn't match one of the request's enum fields
	// (e.g. an unknown "type"/"reason"/"status" value) — never reaches bean validation at all
	// since Jackson fails during deserialization, before the @Valid step runs.
	@ExceptionHandler(HttpMessageNotReadableException::class)
	fun handleMalformedRequest(ex: HttpMessageNotReadableException): ResponseEntity<ApiResponse<Nothing?>> =
		ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY)
			.body(ApiResponse.error("Malformed request body.", ErrorCode.VALIDATION_ERROR.name))

	@ExceptionHandler(AuthenticationException::class)
	fun handleAuthentication(ex: AuthenticationException): ResponseEntity<ApiResponse<Nothing?>> =
		ResponseEntity.status(HttpStatus.UNAUTHORIZED)
			.body(ApiResponse.error("Invalid email or password.", ErrorCode.UNAUTHORIZED.name))

	@ExceptionHandler(AccessDeniedException::class)
	fun handleAccessDenied(ex: AccessDeniedException): ResponseEntity<ApiResponse<Nothing?>> =
		ResponseEntity.status(HttpStatus.FORBIDDEN)
			.body(ApiResponse.error("You don't have permission for this action.", ErrorCode.FORBIDDEN.name))

	@ExceptionHandler(Exception::class)
	fun handleUnexpected(ex: Exception): ResponseEntity<ApiResponse<Nothing?>> {
		log.error("Unhandled exception", ex)
		return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
			.body(ApiResponse.error("Something went wrong. Please try again.", ErrorCode.INTERNAL_SERVER_ERROR.name))
	}
}
