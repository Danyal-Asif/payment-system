package com.learning.paymentsystem.service;

import com.learning.paymentsystem.model.ProcessedEvent;

public interface ProcessedEventWriter {
	void save(ProcessedEvent processedEvent);
}
