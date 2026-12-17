package com.learning.paymentsystem.messaging;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.util.Properties;
import java.util.UUID;

import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.learning.paymentsystem.model.OutboxEvent;
import com.learning.paymentsystem.repository.OutboxEventRepository;

@SpringBootTest(properties = { "app.outbox.publisher.initial-delay=3600000" })
public class OutboxPublisherIntegrationTest {
	@Autowired
	private OutboxEventRepository outboxEventRepository;

	@Autowired
	private OutboxPublisher outboxPublisher;

	@Test
	void shouldPublishedPendingOutBoxEventToKafka() {
		String topic = "payment-completed";

		String aggregateId = UUID.randomUUID().toString();
		String payload = """
				{
				    "transactionId": 1001,
				    "senderAccountId": 1,
				    "receiverAccountId": 2,
				    "amount": 500.00
				}
				""";

		OutboxEvent event = new OutboxEvent(topic, aggregateId, payload);
		event = outboxEventRepository.save(event);
		Long eventId = event.getId();
		Properties properties = new Properties();
		properties.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, "localhost:9092");
		properties.put(ConsumerConfig.GROUP_ID_CONFIG, "outbox-test-" + UUID.randomUUID());
		properties.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName());
		properties.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName());
		properties.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
		boolean messageReceived = false;
		try (KafkaConsumer<String, String> consumer = new KafkaConsumer<>(properties)) {

			consumer.subscribe(java.util.List.of(topic));

			consumer.poll(Duration.ofSeconds(2));

			System.out.println("Consumer initialized successfully");

			outboxPublisher.publishPendingEvents();

			long deadline = System.currentTimeMillis() + 15000;

			while (System.currentTimeMillis() < deadline && !messageReceived) {

				ConsumerRecords<String, String> records = consumer.poll(Duration.ofMillis(500));

				for (ConsumerRecord<String, String> record : records) {

					if (aggregateId.equals(record.key()) && payload.equals(record.value())) {

						messageReceived = true;
						break;
					}
				}
			}

		} catch (Exception e) {
			throw new RuntimeException("Kafka integration test failed", e);
		}

		OutboxEvent publishedEvent = outboxEventRepository.findById(eventId).orElseThrow();

		assertThat(messageReceived).isTrue();
		assertThat(publishedEvent.getStatus()).isEqualTo("PUBLISHED");
		assertThat(publishedEvent.getPublishedAt()).isNotNull();
	}
}
