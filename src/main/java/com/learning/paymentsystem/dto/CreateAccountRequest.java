package com.learning.paymentsystem.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class CreateAccountRequest {
	@NotBlank(message = "Account Holder name is required")
	private String accountHolderName;
	
	
	@NotNull(message = "Initial Balance is required")
	@DecimalMin(value="0.0",message="Initial Balance cannot be negative")
	private BigDecimal initialBalance;


	public String getAccountHolderName() {
		return accountHolderName;
	}


	public void setAccountHolderName(String accountHolderName) {
		this.accountHolderName = accountHolderName;
	}


	public BigDecimal getInitialBalance() {
		return initialBalance;
	}


	public void setInitialBalance(BigDecimal initialBalance) {
		this.initialBalance = initialBalance;
	}
	
	
}
