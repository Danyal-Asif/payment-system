package com.learning.paymentsystem.service;

public interface OutboxEventService {
	public void markAsPublished(Long eventId);
}
