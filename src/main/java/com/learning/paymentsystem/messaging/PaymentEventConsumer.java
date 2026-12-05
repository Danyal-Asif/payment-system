package com.learning.paymentsystem.messaging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.core.JacksonException;
import com.learning.paymentsystem.dto.PaymentCompletedEvent;
import com.learning.paymentsystem.service.impl.PaymentEventProcessingServiceImpl;

import tools.jackson.databind.ObjectMapper;

@Component
public class PaymentEventConsumer {

	private static final Logger log =
            LoggerFactory.getLogger(PaymentEventConsumer.class);
	private final ObjectMapper objectMapper;

	private final PaymentEventProcessingServiceImpl paymentEventProcessingServiceImpl;

	public PaymentEventConsumer(ObjectMapper objectMapper,
			PaymentEventProcessingServiceImpl paymentEventProcessingServiceImpl) {
		this.objectMapper = objectMapper;
		this.paymentEventProcessingServiceImpl = paymentEventProcessingServiceImpl;
	}

	@KafkaListener(topics = "${app.kafka.topics.payment-completed}")
	public void consumePaymentCompleted(String message) {
		try {
		PaymentCompletedEvent event = objectMapper.readValue(message, PaymentCompletedEvent.class);
		paymentEventProcessingServiceImpl.process(event);
		}
		catch (JacksonException e) {

            log.error("Invalid payment event received: {}", message, e);

            throw new IllegalArgumentException(
                    "Unable to deserialize payment event", e
            );
        }
	}
}
