package com.learning.paymentsystem.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.learning.paymentsystem.dto.TransferRequest;
import com.learning.paymentsystem.model.Account;
import com.learning.paymentsystem.repository.AccountRepository;
import com.learning.paymentsystem.service.impl.TransferServiceImpl;

@SpringBootTest
public class TransferConcurrencyTest {
	@Autowired
	private TransferServiceImpl transferServiceImpl;

	@Autowired
	private AccountRepository accountRepository;

	@Test
	void concurrentTransfersShouldNotCauseOverdraft() throws Exception {
//		Account sender = accountRepository.save(new Account("Haris", new BigDecimal("1000.00")));
//
//		Account receiver1 = accountRepository.save(new Account("Jawad", new BigDecimal("0.00")));
//
//		Account receiver2 = accountRepository.save(new Account("Ahmed", new BigDecimal("0.00")));
		CountDownLatch startSignal = new CountDownLatch(1);

		ExecutorService executor = Executors.newFixedThreadPool(2);

		try {
			TransferRequest request1 = new TransferRequest();
			request1.setSenderAccountId(141L);
			request1.setReceiverAccountId(142L);
			request1.setAmount(new BigDecimal("8000.00"));

			TransferRequest request2 = new TransferRequest();
			request2.setSenderAccountId(141L);
			request2.setReceiverAccountId(143L);
			request2.setAmount(new BigDecimal("8000.00"));

			CompletableFuture<Boolean> transfer1 = CompletableFuture.supplyAsync(() -> {
				try {
					startSignal.await();
					transferServiceImpl.transfer(request1, UUID.randomUUID().toString());
					return true;
				} catch (RuntimeException e) {
					return false;
				} catch (InterruptedException e) {
					Thread.currentThread().interrupt();
					throw new RuntimeException(e);
				}
			}, executor);

			CompletableFuture<Boolean> transfer2 = CompletableFuture.supplyAsync(() -> {
				try {
					startSignal.await();
					transferServiceImpl.transfer(request2, UUID.randomUUID().toString());
					return true;
				} catch (RuntimeException e) {
					return false;
				} catch (InterruptedException e) {
					Thread.currentThread().interrupt();
					throw new RuntimeException(e);
				}
			}, executor);

			startSignal.countDown();

			boolean result1 = transfer1.join();
			boolean result2 = transfer2.join();

			assertThat(result1 ^ result2).isTrue();

			Account updatedSender = accountRepository.findById(141L).orElseThrow();
			Account updatedReceiver1 = accountRepository.findById(142L).orElseThrow();
			Account updatedReceiver2 = accountRepository.findById(143L).orElseThrow();

			assertThat(updatedSender.getBalance()).isEqualByComparingTo("2000");
			BigDecimal totalReceived = updatedReceiver1.getBalance().add(updatedReceiver2.getBalance());

			assertThat(totalReceived).isEqualByComparingTo("8000.00");
		} finally {
			executor.shutdownNow();
		}
	}

}
