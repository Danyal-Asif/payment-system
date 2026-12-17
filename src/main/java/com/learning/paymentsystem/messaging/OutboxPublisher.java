package com.learning.paymentsystem.messaging;

import java.util.List;
import java.util.concurrent.ExecutionException;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.learning.paymentsystem.model.OutboxEvent;
import com.learning.paymentsystem.repository.OutboxEventRepository;
import com.learning.paymentsystem.service.OutboxEventService;

@ConditionalOnProperty(
	    name = "app.outbox.publisher.enabled",
	    havingValue = "true",
	    matchIfMissing = true
	)
@Component
public class OutboxPublisher {
	private static final Logger log = LoggerFactory.getLogger(OutboxPublisher.class);

	private final OutboxEventRepository outboxEventRepository;
	private final OutboxEventService outboxEventService;
	private final KafkaTemplate<String, String> kafkaTemplate;

	@Value("${app.kafka.topics.payment-completed}")
	private String topic;

	public OutboxPublisher(OutboxEventRepository outboxEventRepository, OutboxEventService outboxEventService,
			KafkaTemplate<String, String> kafkaTemplate) {
		this.outboxEventRepository = outboxEventRepository;
		this.outboxEventService = outboxEventService;
		this.kafkaTemplate = kafkaTemplate;
	}

	@Scheduled(initialDelayString = "${app.outbox.publisher.initial-delay:0}",
			fixedDelayString = "${app.outbox.publisher.delay:5000}")
	public void publishPendingEvents() {
		List<OutboxEvent> pendingEvents = outboxEventRepository.findTop100ByStatusOrderByCreatedAtAsc("PENDING");
		for (OutboxEvent event : pendingEvents) {
			try {
				kafkaTemplate.send(topic, event.getAggregateId(), event.getPayload()).get();
				outboxEventService.markAsPublished(event.getId());
				log.info("Outbox event {} successfully published", event.getId());
			} catch (InterruptedException e) {
				Thread.currentThread().interrupt();
				log.error("Outbox publishing interrupted", e);
				break;
			} catch (ExecutionException | RuntimeException e) {
				log.error("Failed to publish outbox event {}. It will be retried.", event.getId(), e);

			}
		}
	}
}
