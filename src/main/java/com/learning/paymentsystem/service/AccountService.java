package com.learning.paymentsystem.service;

import java.math.BigDecimal;

import com.learning.paymentsystem.model.Account;


public interface AccountService {
	Account createAccount(String accountHolderName, BigDecimal initialBalance);

	Account getAccoundById(Long id);
}
