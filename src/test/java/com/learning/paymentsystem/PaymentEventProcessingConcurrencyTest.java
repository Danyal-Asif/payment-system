package com.learning.paymentsystem;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.learning.paymentsystem.dto.PaymentCompletedEvent;
import com.learning.paymentsystem.repository.ProcessedEventRepository;
import com.learning.paymentsystem.service.PaymentEventProcessingService;

@SpringBootTest(properties= {"app.outbox.pubisher.enabled=false"})
public class PaymentEventProcessingConcurrencyTest {

	@Autowired
	private PaymentEventProcessingService paymentEventProcessingService;
	
	@Autowired
	private ProcessedEventRepository processedEventRepository;
	
	@Test
	void shouldProcessConcurrentDuplicateEventsOnlyOnce() throws Exception{
		Long transactionId=System.currentTimeMillis();
		String eventId="PAYMENT_COMPLETED"+transactionId;
		PaymentCompletedEvent event=new PaymentCompletedEvent(transactionId,162L,163L,new BigDecimal("1500.00"),LocalDateTime.now());
		int numberOfThreads=2;
		CountDownLatch ready=new CountDownLatch(numberOfThreads);
		CountDownLatch start = new CountDownLatch(1);
		try(ExecutorService executor=Executors.newFixedThreadPool(numberOfThreads)){
			Future<?> taskA=executor.submit(()->{
				ready.countDown();
				start.await();
				paymentEventProcessingService.process(event);
				return null;
			});
			
			Future<?> taskB=executor.submit(()->{
				ready.countDown();
				start.await();
				paymentEventProcessingService.process(event);
				return null;
			});
			
			assertThat(ready.await(5,TimeUnit.SECONDS)).isTrue();
			start.countDown();
			taskA.get(10,TimeUnit.SECONDS);
			taskB.get(10,TimeUnit.SECONDS);
		}
		assertThat(processedEventRepository.findAll().stream().filter(processedEvent -> eventId.equals(processedEvent.getEventId())).count()).isEqualTo(1);
	}
}
