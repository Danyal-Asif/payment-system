package com.learning.paymentsystem.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name="transactions")
public class Transaction {
	@Id
	@GeneratedValue(strategy =  GenerationType.IDENTITY)
	private Long id;
	
	@ManyToOne
	@JoinColumn(name="sender_account_id", nullable =false)
	private Account sender;
	
	@ManyToOne
	@JoinColumn(name="receiver_account_id", nullable =false)
	private Account receiver;
	
	@Column(nullable=false,precision = 19,scale =2)
	private BigDecimal amount;
	
	@Column(nullable=false)
	private LocalDateTime createdAt;
	
	@Column(nullable = false)
	private String status;
	
	@Column(name="idempotency_key",nullable=false,unique=true,length=100)
	private String idempotencyKey;
	
	protected Transaction() {}

	public Transaction(Account sender, Account receiver, BigDecimal amount,String idempotencyKey) {
		this.sender = sender;
		this.receiver = receiver;
		this.amount = amount;
		this.idempotencyKey=idempotencyKey;
		this.createdAt = LocalDateTime.now();
		this.status = "SUCCESS";
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public Account getSender() {
		return sender;
	}

	public void setSender(Account sender) {
		this.sender = sender;
	}

	public Account getReceiver() {
		return receiver;
	}

	public void setReceiver(Account receiver) {
		this.receiver = receiver;
	}

	public BigDecimal getAmount() {
		return amount;
	}

	public void setAmount(BigDecimal amount) {
		this.amount = amount;
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(LocalDateTime createdAt) {
		this.createdAt = createdAt;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getIdempotencyKey() {
		return idempotencyKey;
	}

	public void setIdempotencyKey(String idempotencyKey) {
		this.idempotencyKey = idempotencyKey;
	}
		
}
