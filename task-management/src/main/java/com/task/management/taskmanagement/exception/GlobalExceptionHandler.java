package com.task.management.taskmanagement.exception;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

	@ExceptionHandler(TaskNotFoundException.class)
	public org.springframework.http.ResponseEntity<Map<String, Object>> handleTaskNotFound(TaskNotFoundException ex) {
		return buildError(HttpStatus.NOT_FOUND, ex.getMessage());
	}

	@ExceptionHandler(BadRequestException.class)
	public org.springframework.http.ResponseEntity<Map<String, Object>> handleBadRequest(BadRequestException ex) {
		return buildError(HttpStatus.BAD_REQUEST, ex.getMessage());
	}

	@ExceptionHandler(HttpMessageNotReadableException.class)
	public org.springframework.http.ResponseEntity<Map<String, Object>> handleInvalidJson(HttpMessageNotReadableException ex) {
		return buildError(HttpStatus.BAD_REQUEST, "Invalid request body");
	}

	@ExceptionHandler(MethodArgumentTypeMismatchException.class)
	public org.springframework.http.ResponseEntity<Map<String, Object>> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
		return buildError(HttpStatus.BAD_REQUEST, "Invalid value for parameter: " + ex.getName());
	}

	@ExceptionHandler(Exception.class)
	public org.springframework.http.ResponseEntity<Map<String, Object>> handleGeneric(Exception ex) {
		return buildError(HttpStatus.INTERNAL_SERVER_ERROR, "Internal server error");
	}

	private org.springframework.http.ResponseEntity<Map<String, Object>> buildError(HttpStatus status, String message) {
		Map<String, Object> body = new LinkedHashMap<>();
		body.put("timestamp", LocalDateTime.now());
		body.put("status", status.value());
		body.put("error", status.getReasonPhrase());
		body.put("message", message);
		return org.springframework.http.ResponseEntity.status(status).body(body);
	}
}
