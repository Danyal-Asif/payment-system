package com.learning.paymentsystem.service;

import com.learning.paymentsystem.dto.PaymentCompletedEvent;

public interface PaymentEventProcessingService {
	public void process(PaymentCompletedEvent event);
}
