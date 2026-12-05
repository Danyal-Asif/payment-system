package com.learning.paymentsystem.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

public class TransferRequest {
	@NotNull(message="Sender Account ID is required")
	private Long senderAccountId;

	@NotNull(message="Receiver Account ID is required")
	private Long receiverAccountId;
	
	@NotNull(message="Transfer amount is required")
	@DecimalMin(value="0.01", message="Transfer amount must be greater then zero")
	private BigDecimal amount;

	public Long getSenderAccountId() {
		return senderAccountId;
	}

	public void setSenderAccountId(Long senderAccountId) {
		this.senderAccountId = senderAccountId;
	}

	public Long getReceiverAccountId() {
		return receiverAccountId;
	}

	public void setReceiverAccountId(Long receiverAccountId) {
		this.receiverAccountId = receiverAccountId;
	}

	public BigDecimal getAmount() {
		return amount;
	}

	public void setAmount(BigDecimal amount) {
		this.amount = amount;
	}
	
}
