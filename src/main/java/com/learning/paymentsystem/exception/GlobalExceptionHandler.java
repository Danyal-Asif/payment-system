package com.learning.paymentsystem.exception;

import java.time.LocalDateTime;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.learning.paymentsystem.dto.ApiErrorResponse;

@RestControllerAdvice
public class GlobalExceptionHandler {

	@ExceptionHandler(RuntimeException.class)
	public ResponseEntity<ApiErrorResponse> handleRuntimeException(RuntimeException exception){
		ApiErrorResponse response=new ApiErrorResponse(
			LocalDateTime.now(),
			HttpStatus.UNPROCESSABLE_CONTENT.value(),
			"Unprocessable Entity",
			exception.getMessage()
				);
		return ResponseEntity.status(HttpStatus.UNPROCESSABLE_CONTENT)
				.body(response);
	}
	
	@ExceptionHandler(InsufficientBalanceException.class)
	public ResponseEntity<ApiErrorResponse> handleInsufficentBalance(InsufficientBalanceException exception){
		ApiErrorResponse response=new ApiErrorResponse(LocalDateTime.now(),
				HttpStatus.UNPROCESSABLE_ENTITY.value(),
				"Unprocessable Entity",
				exception.getMessage());
		return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(response);
	}
	
	@ExceptionHandler(AccountNotFoundException.class)
	public ResponseEntity<ApiErrorResponse> handleAccountNotFound(AccountNotFoundException accountNotFoundException){
		ApiErrorResponse response=new ApiErrorResponse(LocalDateTime.now(),
				HttpStatus.NOT_FOUND.value(),
			    "Not Found",
				accountNotFoundException.getMessage()
				);
		return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
	}
	
	@ExceptionHandler(InvalidTransferException.class)
	public ResponseEntity<ApiErrorResponse> handleInvalidTransferException(InvalidTransferException exception){
		ApiErrorResponse response=new ApiErrorResponse(LocalDateTime.now(),
				HttpStatus.BAD_REQUEST.value(),
				"Bad Request",
				exception.getMessage()
				);
		return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
	}
	
	@ExceptionHandler(IdempotencyConflictException.class)
	public ResponseEntity<ApiErrorResponse> handleIdempotencyConflictException(IdempotencyConflictException exception){
		ApiErrorResponse response=new ApiErrorResponse(LocalDateTime.now(),
				HttpStatus.CONFLICT.value(),
				"Conflict",
				exception.getMessage()
				);
		return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
	}
	
	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<ApiErrorResponse> handleValidationException(
	        MethodArgumentNotValidException exception) {

	    String errorMessage = exception.getBindingResult()
	            .getFieldErrors()
	            .stream()
	            .map(error -> error.getField() + ": " + error.getDefaultMessage())
	            .findFirst()
	            .orElse("Invalid request");

	    ApiErrorResponse response = new ApiErrorResponse(
	            LocalDateTime.now(),
	            HttpStatus.BAD_REQUEST.value(),
	            "Bad Request",
	            errorMessage
	    );

	    return ResponseEntity
	            .status(HttpStatus.BAD_REQUEST)
	            .body(response);
	}
	
	@ExceptionHandler(Exception.class)
	public ResponseEntity<ApiErrorResponse> handleUnexpectedException(Exception exception){
		ApiErrorResponse response=new ApiErrorResponse(LocalDateTime.now(),
				HttpStatus.INTERNAL_SERVER_ERROR.value(),
				"Internal Server Error",
				"An unexpected error occurred"
				);
		return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
	}
}
