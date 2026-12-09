package com.learning.paymentsystem.service.impl;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.stereotype.Service;

import com.learning.paymentsystem.exception.AccountNotFoundException;
import com.learning.paymentsystem.model.Account;
import com.learning.paymentsystem.repository.AccountRepository;
import com.learning.paymentsystem.service.AccountService;

@Service
public class AccountServiceImpl implements AccountService{
	
	private final AccountRepository accountRepo;
	
	public AccountServiceImpl(AccountRepository repo) {
		this.accountRepo=repo;
	}
	@Override
	public Account createAccount(String accountHolderName, BigDecimal initialBalance) {
		// TODO Auto-generated method stub
		Account account=new Account(accountHolderName,initialBalance);
		accountRepo.save(account);
		return account;
	}

	@Override
	public Account getAccoundById(Long id) {
		// TODO Auto-generated method stub
		return accountRepo.findById(id).orElseThrow(() ->
        new AccountNotFoundException("Account not found with ID: " + id)
    );
	}
	
}
