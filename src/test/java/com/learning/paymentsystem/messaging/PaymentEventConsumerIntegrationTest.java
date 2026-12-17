package com.learning.paymentsystem.messaging;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.core.KafkaTemplate;

import com.learning.paymentsystem.repository.ProcessedEventRepository;

@SpringBootTest(properties = {
	    "app.outbox.publisher.enabled=false"
	})
public class PaymentEventConsumerIntegrationTest {

	@Autowired
	private KafkaTemplate<String, String> kafkaTemplate;
	
	@Autowired
	private ProcessedEventRepository processedEventRepository;
	
	@Value("${app.kafka.topics.payment-completed}")
	private String topic;
	
	@Test
	void shouldConsumePaymentEventAndSaveItInDatabase() throws Exception{
		Long transactionId=System.currentTimeMillis();
		String eventId="PAYMENT_COMPLETED"+transactionId;
		
		String message = """
                {
                    "transactionId": %d,
                    "senderAccountId": 1,
                    "receiverAccountId": 2,
                    "amount": 500.00,
                    "occurredAt": "%s"
                }
                """.formatted(transactionId,LocalDateTime.now());
		
		kafkaTemplate.send(topic,message).get(10,TimeUnit.SECONDS);
		
		long deadLine=System.nanoTime()+Duration.ofSeconds(15).toNanos();
		
		boolean eventProcessed=false;
		
		while(System.nanoTime()<deadLine) {
			if(processedEventRepository.existsById(eventId)) {
				eventProcessed=true;
				break;
			}
		}
		
		assertThat(eventProcessed).as("The Kafka listener should save the processed event in MySQL").isTrue();
	}
	
	@Test
	void shouldIgnoreDuplicatePaymentEvents() throws Exception{
		Long transactionId=System.currentTimeMillis();
		String eventId="PAYMENT_COMPLETED"+transactionId;
		
		String message = """
                {
                    "transactionId": %d,
                    "senderAccountId": 1,
                    "receiverAccountId": 2,
                    "amount": 500.00,
                    "occurredAt": "%s"
                }
                """.formatted(transactionId,LocalDateTime.now());
		
		kafkaTemplate.send(topic,message).get(10,TimeUnit.SECONDS);
		kafkaTemplate.send(topic,message).get(10,TimeUnit.SECONDS);
		
		long deadLine=System.nanoTime()+Duration.ofSeconds(15).toNanos();
			
		while(System.nanoTime()<deadLine) {
			if(processedEventRepository.existsById(eventId)) {
				break;
			}
		}
		
		assertThat(processedEventRepository.existsById(eventId)).isTrue();
		assertThat(processedEventRepository.findAll().stream().filter(event->eventId.equals(event.getEventId())).count()).isEqualTo(1);
	}
}
