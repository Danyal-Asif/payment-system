package com.learning.paymentsystem.exception;

import java.time.LocalDateTime;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

	@ExceptionHandler(RuntimeException.class)
	public ResponseEntity<Map<String,Object>> handleRuntimeException(RuntimeException exception){
		Map<String,Object> response=Map.of(
			"timestamp",LocalDateTime.now().toString(),
			"status",HttpStatus.UNPROCESSABLE_CONTENT.value(),
			"error","Unprocessable Entity",
			"message",exception.getMessage()
				);
		return ResponseEntity.status(HttpStatus.UNPROCESSABLE_CONTENT)
				.body(response);
	}
	
}
