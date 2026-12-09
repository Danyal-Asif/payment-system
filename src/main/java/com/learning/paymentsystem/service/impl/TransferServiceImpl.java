package com.learning.paymentsystem.service.impl;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.learning.paymentsystem.dto.PaymentCompletedEvent;
import com.learning.paymentsystem.dto.TransferRequest;
import com.learning.paymentsystem.exception.AccountNotFoundException;
import com.learning.paymentsystem.exception.IdempotencyConflictException;
import com.learning.paymentsystem.exception.InsufficientBalanceException;
import com.learning.paymentsystem.exception.InvalidTransferException;
import com.learning.paymentsystem.model.Account;
import com.learning.paymentsystem.model.OutboxEvent;
import com.learning.paymentsystem.model.Transaction;
import com.learning.paymentsystem.repository.AccountRepository;
import com.learning.paymentsystem.repository.OutboxEventRepository;
import com.learning.paymentsystem.repository.TransactionRepository;
import com.learning.paymentsystem.service.TransferService;

import tools.jackson.databind.ObjectMapper;

@Service
public class TransferServiceImpl implements TransferService {

	private final AccountRepository accountRepo;
	private final TransactionRepository transactionRepo;
	private final OutboxEventRepository outboxEventRepository;
	private ObjectMapper objectMapper;

	public TransferServiceImpl(AccountRepository accountRepository, TransactionRepository transactionRepository,
			OutboxEventRepository outboxEventRepository, ObjectMapper objectMapper) {
		this.accountRepo = accountRepository;
		this.transactionRepo = transactionRepository;
		this.outboxEventRepository = outboxEventRepository;
		this.objectMapper = objectMapper;
	}

	@Override
	@Transactional
	public Transaction transfer(TransferRequest request, String idempotencyKey) {
		// TODO Auto-generated method stub
		if (request.getSenderAccountId().equals(request.getReceiverAccountId())) {
			throw new InvalidTransferException("Sender and Receiver cannot be the same account");
		}

		Transaction existingTransaction = transactionRepo.findByIdempotencyKey(idempotencyKey).orElse(null);

		if (existingTransaction != null) {
			return validateAndReturnExisting(existingTransaction, request);
		}

		Long firstId = request.getSenderAccountId().compareTo(request.getReceiverAccountId()) < 0
				? request.getSenderAccountId()
				: request.getReceiverAccountId();

		Long secondId = firstId.equals(request.getReceiverAccountId()) ? request.getSenderAccountId()
				: request.getReceiverAccountId();
		Account firstAccount = accountRepo.findByIdForUpdate(firstId);

		if (firstAccount == null) {
			throw new AccountNotFoundException("Account not found: " + firstId);
		}

		Account secondAccount = accountRepo.findByIdForUpdate(secondId);

		if (secondAccount == null) {
			throw new AccountNotFoundException("Account not found: " + secondId);
		}

		Account sender = firstAccount.getId().equals(request.getSenderAccountId()) ? firstAccount : secondAccount;
		Account receiver = firstAccount.getId().equals(request.getReceiverAccountId()) ? firstAccount : secondAccount;

		existingTransaction = transactionRepo.findByIdempotencyKey(idempotencyKey).orElse(null);

		if (existingTransaction != null) {
			return validateAndReturnExisting(existingTransaction, request);
		}

		BigDecimal amount = request.getAmount();

		if (sender.getBalance().compareTo(amount) < 0) {
			throw new InsufficientBalanceException("Insufficent balance");
		}

		sender.setBalance(sender.getBalance().subtract(amount));
		receiver.setBalance(receiver.getBalance().add(amount));
		Transaction transaction = new Transaction(sender, receiver, amount, idempotencyKey);
		Transaction savedTransaction = transactionRepo.save(transaction);
		PaymentCompletedEvent event = new PaymentCompletedEvent(savedTransaction.getId(),
				savedTransaction.getSender().getId(), savedTransaction.getReceiver().getId(),
				savedTransaction.getAmount(), LocalDateTime.now());

		String payload = objectMapper.writeValueAsString(event);
		OutboxEvent outboxEvent = new OutboxEvent("PAYMENT_COMPLETED", savedTransaction.getId().toString(), payload);
		outboxEventRepository.save(outboxEvent);
		return savedTransaction;
	}

	private Transaction validateAndReturnExisting(Transaction transaction, TransferRequest request) {
		boolean sameRequest = transaction.getSender().getId().equals(request.getSenderAccountId())
				&& transaction.getReceiver().getId().equals(request.getReceiverAccountId())
				&& transaction.getAmount().compareTo(request.getAmount()) == 0;

		if (!sameRequest) {
			throw new IdempotencyConflictException("Idempotency key was already used for a different request");
		}
		return transaction;
	}

}
