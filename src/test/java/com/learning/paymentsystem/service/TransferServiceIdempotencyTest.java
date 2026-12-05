package com.learning.paymentsystem.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import com.learning.paymentsystem.dto.PaymentCompletedEvent;
import com.learning.paymentsystem.dto.TransferRequest;
import com.learning.paymentsystem.model.Account;
import com.learning.paymentsystem.model.Transaction;
import com.learning.paymentsystem.repository.AccountRepository;
import com.learning.paymentsystem.repository.OutboxEventRepository;
import com.learning.paymentsystem.repository.ProcessedEventRepository;
import com.learning.paymentsystem.repository.TransactionRepository;
import com.learning.paymentsystem.service.impl.PaymentEventProcessingServiceImpl;
import com.learning.paymentsystem.service.impl.TransferServiceImpl;

@SpringBootTest
@Transactional
public class TransferServiceIdempotencyTest {
	@Autowired
	private TransferServiceImpl serviceImpl;

	@Autowired
	private AccountRepository accountRepository;

	@Autowired
	private TransactionRepository transactionRepository;
	
	@Autowired
	private OutboxEventRepository outboxEventRepository;
	
	@Autowired
	private PaymentEventProcessingServiceImpl paymentEventProcessingService;
	
	@Autowired
	private ProcessedEventRepository processedEventRepository;
	
	@Test
	void sameIdempotencyKeyShouldProcessPaymentOnlyOnce() {
		Account sender = accountRepository.save(new Account("Haris", new BigDecimal("10000.00")));
		Account receiver = accountRepository.save(new Account("Jawad", new BigDecimal("0.00")));

		long initialTransactionCount = transactionRepository.count();

		TransferRequest request = new TransferRequest();
		request.setSenderAccountId(sender.getId());
		request.setReceiverAccountId(receiver.getId());
		request.setAmount(new BigDecimal("2000.00"));

		String idempotencyKey = UUID.randomUUID().toString();

		Transaction firstResponse = serviceImpl.transfer(request, idempotencyKey);

		Transaction secondResponse = serviceImpl.transfer(request, idempotencyKey);

		assertThat(firstResponse.getId()).isEqualTo(secondResponse.getId());

		assertThat(transactionRepository.count()).isEqualTo(initialTransactionCount + 1);

		Account updatedSender = accountRepository.findById(sender.getId()).orElseThrow();
		Account updatedReceiver = accountRepository.findById(receiver.getId()).orElseThrow();

		assertThat(updatedSender.getBalance()).isEqualByComparingTo("8000.00");
		assertThat(updatedReceiver.getBalance()).isEqualByComparingTo("2000.00");

	}

	@Test
	void transferShouldFailWhenSenderHasInsufficientBalance() {

		// Arrange: Create accounts.

		Account sender = accountRepository.save(new Account("Haris", new BigDecimal("1000.00")));

		Account receiver = accountRepository.save(new Account("Jawad", new BigDecimal("0.00")));

		long initialTransactionCount = transactionRepository.count();

		TransferRequest request = new TransferRequest();

		request.setSenderAccountId(sender.getId());
		request.setReceiverAccountId(receiver.getId());
		request.setAmount(new BigDecimal("2000.00"));

		String idempotencyKey = UUID.randomUUID().toString();

		// Act & Assert: Transfer should fail.

		assertThatThrownBy(() -> serviceImpl.transfer(request, idempotencyKey)).isInstanceOf(RuntimeException.class);

		// Assert: Balances should remain unchanged.

		Account updatedSender = accountRepository.findById(sender.getId()).orElseThrow();

		Account updatedReceiver = accountRepository.findById(receiver.getId()).orElseThrow();

		assertThat(updatedSender.getBalance()).isEqualByComparingTo("1000.00");

		assertThat(updatedReceiver.getBalance()).isEqualByComparingTo("0.00");

		// Assert: No transaction should be recorded.

		assertThat(transactionRepository.count()).isEqualTo(initialTransactionCount);
	}

	@Test
	void sameIdempotencyKeyWithDifferentAmountShouldBeRejected() {
		Account sender = accountRepository.save(new Account("Haris", new BigDecimal("10000.00")));

		Account receiver = accountRepository.save(new Account("Jawad", new BigDecimal("0.00")));

		long initialTransactionCount = transactionRepository.count();

		String idempotencyKey = UUID.randomUUID().toString();

		TransferRequest firstRequest = new TransferRequest();
		firstRequest.setSenderAccountId(sender.getId());
		firstRequest.setReceiverAccountId(receiver.getId());
		firstRequest.setAmount(new BigDecimal("2000.00"));

		serviceImpl.transfer(firstRequest, idempotencyKey);

		TransferRequest secondRequest = new TransferRequest();
		secondRequest.setSenderAccountId(sender.getId());
		secondRequest.setReceiverAccountId(receiver.getId());
		secondRequest.setAmount(new BigDecimal("3000.00"));

		assertThatThrownBy(() -> serviceImpl.transfer(secondRequest, idempotencyKey))
				.isInstanceOf(IllegalArgumentException.class);

		assertThat(transactionRepository.count()).isEqualTo(initialTransactionCount + 1);

		Account updatedSender = accountRepository.findById(sender.getId()).orElseThrow();
		Account updatedReceiver = accountRepository.findById(receiver.getId()).orElseThrow();

		assertThat(updatedSender.getBalance()).isEqualByComparingTo("8000");
		assertThat(updatedReceiver.getBalance()).isEqualByComparingTo("2000");
	}

	@Test
	void transferToSameAccountShouldBeRejected() {
		Account account = accountRepository.save(new Account("Haris", new BigDecimal("10000.00")));

		long initialTransactionCount = transactionRepository.count();

		TransferRequest request = new TransferRequest();
		request.setSenderAccountId(account.getId());
		request.setReceiverAccountId(account.getId());
		request.setAmount(new BigDecimal("1000"));

		String idempotencyKey = UUID.randomUUID().toString();

		assertThatThrownBy(() -> serviceImpl.transfer(request, idempotencyKey))
				.isInstanceOf(IllegalArgumentException.class);

		Account updatedAccount = accountRepository.findById(account.getId()).orElseThrow();

		assertThat(updatedAccount.getBalance()).isEqualByComparingTo("10000");

		assertThat(transactionRepository.count()).isEqualTo(initialTransactionCount);
	}

	@Test
	void differentIdempotencyKeysShouldProcessSeparatePayments() {
		Account sender = accountRepository.save(new Account("Haris", new BigDecimal("10000.00")));

		Account receiver = accountRepository.save(new Account("Jawad", new BigDecimal("0.00")));

		long initialTransactionCount = transactionRepository.count();

		TransferRequest request = new TransferRequest();
		request.setSenderAccountId(sender.getId());
		request.setReceiverAccountId(receiver.getId());
		request.setAmount(new BigDecimal("2000"));
		
		String firstKey=UUID.randomUUID().toString();
		String secondKey=UUID.randomUUID().toString();
		
		Transaction firstTransaction=serviceImpl.transfer(request, firstKey);
		Transaction secondTransaction=serviceImpl.transfer(request, secondKey);
		
		assertThat(firstTransaction.getId()).isNotEqualTo(secondTransaction.getId());
		
		assertThat(transactionRepository.count()).isEqualTo(initialTransactionCount+2);
		
		Account updatedSender=accountRepository.findById(sender.getId()).orElseThrow();
		Account updatedReceiver=accountRepository.findById(receiver.getId()).orElseThrow();
		
		assertThat(updatedSender.getBalance()).isEqualByComparingTo("6000");
		assertThat(updatedReceiver.getBalance()).isEqualByComparingTo("4000");
	}
	
	@Test
	void successfulTransferShouldCreateOutBoxEvent() {
		Account sender = accountRepository.save(new Account("Haris", new BigDecimal("10000.00")));

		Account receiver = accountRepository.save(new Account("Jawad", new BigDecimal("0.00")));

		long initialOutBoxCount = outboxEventRepository.count();
		
		String idempotencyKey=UUID.randomUUID().toString();
		
		TransferRequest request=new TransferRequest();
		
		request.setSenderAccountId(sender.getId());
		request.setReceiverAccountId(receiver.getId());
		request.setAmount(new BigDecimal("500"));
		
		serviceImpl.transfer(request, idempotencyKey);
		
		assertThat(outboxEventRepository.count()).isEqualTo(initialOutBoxCount+1);
		
	}
	
	@Test
	void failedTransferShouldNotCreateOutboxEvent() {
		Account sender = accountRepository.save(new Account("Haris", new BigDecimal("1000.00")));

		Account receiver = accountRepository.save(new Account("Jawad", new BigDecimal("0.00")));
		
		long initialOutBoxCount = outboxEventRepository.count();
		
		String idempotencyKey=UUID.randomUUID().toString();
		
		TransferRequest request=new TransferRequest();
		
		request.setSenderAccountId(sender.getId());
		request.setReceiverAccountId(receiver.getId());
		request.setAmount(new BigDecimal("2000"));
		
		assertThatThrownBy(()->serviceImpl.transfer(request, idempotencyKey)).isInstanceOf(RuntimeException.class);
		assertThat(outboxEventRepository.count()).isEqualTo(initialOutBoxCount);
	}
	
	@Test
	void validPaymentEventShouldBeProcessed() {
		long initialProcessedCount=processedEventRepository.count();
		PaymentCompletedEvent event=new PaymentCompletedEvent(90001L, 1L, 2L, new BigDecimal("2000"), LocalDateTime.now());
		paymentEventProcessingService.process(event);
		assertThat(processedEventRepository.count()).isEqualTo(initialProcessedCount+1);
		
	}
	
	@Test
	void duplicatePaymentEventShouldBeProcessedOnlyOnce() {
		long initialProcessedCount=processedEventRepository.count();
		PaymentCompletedEvent event=new PaymentCompletedEvent(90001L, 1L, 2L, new BigDecimal("3000"), LocalDateTime.now());
		paymentEventProcessingService.process(event);
		paymentEventProcessingService.process(event);
		assertThat(processedEventRepository.count()).isEqualTo(initialProcessedCount+1);
	}
}
