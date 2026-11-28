package com.example.emailreplieragent.common;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;

@RestControllerAdvice
class GlobalExceptionHandler {

	@ExceptionHandler(ResourceNotFoundException.class)
	ResponseEntity<ApiError> handleNotFound(ResourceNotFoundException exception) {
		return buildResponse(HttpStatus.NOT_FOUND, exception.getMessage());
	}

	@ExceptionHandler(BusinessRuleException.class)
	ResponseEntity<ApiError> handleBusinessRule(BusinessRuleException exception) {
		return buildResponse(HttpStatus.UNPROCESSABLE_CONTENT, exception.getMessage());
	}

	@ExceptionHandler(IllegalArgumentException.class)
	ResponseEntity<ApiError> handleBadRequest(IllegalArgumentException exception) {
		return buildResponse(HttpStatus.BAD_REQUEST, exception.getMessage());
	}

	@ExceptionHandler(DataIntegrityViolationException.class)
	ResponseEntity<ApiError> handleConflict(DataIntegrityViolationException exception) {
		return buildResponse(HttpStatus.CONFLICT, "Resource already exists or violates data integrity constraints");
	}

	private ResponseEntity<ApiError> buildResponse(HttpStatus status, String message) {
		ApiError body = new ApiError(Instant.now(), status.value(), status.getReasonPhrase(), message);
		return ResponseEntity.status(status).body(body);
	}
}
