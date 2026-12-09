package com.learning.paymentsystem.exception;

public class InvalidTransferException extends RuntimeException {
	
	public InvalidTransferException(String message) {
		super(message);
	}
}
