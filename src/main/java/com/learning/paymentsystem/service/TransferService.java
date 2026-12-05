package com.learning.paymentsystem.service;

import com.learning.paymentsystem.dto.TransferRequest;
import com.learning.paymentsystem.model.Transaction;

public interface TransferService {
	Transaction transfer(TransferRequest request,String idempotencyKey);
}
