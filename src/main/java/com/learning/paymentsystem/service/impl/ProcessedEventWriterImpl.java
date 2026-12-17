package com.learning.paymentsystem.service.impl;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.learning.paymentsystem.model.ProcessedEvent;
import com.learning.paymentsystem.repository.ProcessedEventRepository;
import com.learning.paymentsystem.service.ProcessedEventWriter;

@Service
public class ProcessedEventWriterImpl implements ProcessedEventWriter{

	private final ProcessedEventRepository processedEventRepository;
	
	public ProcessedEventWriterImpl(ProcessedEventRepository processedEventRepository) {
		this.processedEventRepository=processedEventRepository;
	}

	@Override
	@Transactional(propagation = Propagation.REQUIRES_NEW)
	public void save(ProcessedEvent processedEvent) {
		processedEventRepository.saveAndFlush(processedEvent);
		
	}
	
}
