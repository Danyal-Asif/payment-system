package com.learning.paymentsystem.exception;

public class IdempotencyConflictException extends RuntimeException{
	public IdempotencyConflictException(String message) {
		super(message);
	}

}
