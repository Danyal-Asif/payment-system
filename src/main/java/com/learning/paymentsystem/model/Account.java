package com.learning.paymentsystem.model;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name="accounts")
public class Account {
	@Id
	@GeneratedValue(strategy=GenerationType.IDENTITY)
	private Long Id;
	@Column(nullable=false)
	private String accountHolderName;
	@Column(nullable=false,precision=19,scale=2)
	private BigDecimal balance;
	
	protected Account() {}
	public Account(Long Id, String accountHolderName, BigDecimal balance) {
		this.Id = Id;
		this.accountHolderName = accountHolderName;
		this.balance = balance;
	}
	
	public Account(String accountHolderName,BigDecimal balance) {
		this.accountHolderName=accountHolderName;
		this.balance=balance;
	}
	
	public Long getId() {
		return Id;
	}
	public void setId(Long Id) {
		this.Id = Id;
	}
	public String getAccountHolderName() {
		return accountHolderName;
	}
	public void setAccountHolderName(String accountHolderName) {
		this.accountHolderName = accountHolderName;
	}
	public BigDecimal getBalance() {
		return balance;
	}
	public void setBalance(BigDecimal balance) {
		this.balance = balance;
	}
	
	
	
}
