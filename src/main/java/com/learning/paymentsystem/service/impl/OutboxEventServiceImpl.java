package com.learning.paymentsystem.service.impl;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.learning.paymentsystem.model.OutboxEvent;
import com.learning.paymentsystem.repository.OutboxEventRepository;
import com.learning.paymentsystem.service.OutboxEventService;

@Service
public class OutboxEventServiceImpl implements OutboxEventService {
	private final OutboxEventRepository outboxEventRepository;

	public OutboxEventServiceImpl(OutboxEventRepository outboxEventRepository) {
		this.outboxEventRepository = outboxEventRepository;
	}

	@Override
	@Transactional
	public void markAsPublished(Long eventId) {
		// TODO Auto-generated method stub
		OutboxEvent event = outboxEventRepository.findById(eventId)
				.orElseThrow(() -> new IllegalStateException("Outbox event not found: " + eventId));
		event.markPublished();
	}

}
