package com.learning.paymentsystem.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.learning.paymentsystem.dto.TransferRequest;
import com.learning.paymentsystem.model.Transaction;
import com.learning.paymentsystem.service.TransferService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/transfers")
public class TransferController {
	private final TransferService transferService;
	
	public TransferController(TransferService service) {
		this.transferService=service;
	}
	
	@PostMapping
	public Transaction transfer(@Valid @RequestBody TransferRequest request,@RequestHeader("Idempotency-Key") String idempotencyKey) {
		return transferService.transfer(request,idempotencyKey);
	}
}
