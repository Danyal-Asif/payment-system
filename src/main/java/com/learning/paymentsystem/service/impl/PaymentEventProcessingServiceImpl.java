package com.learning.paymentsystem.service.impl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.learning.paymentsystem.dto.PaymentCompletedEvent;
import com.learning.paymentsystem.model.ProcessedEvent;
import com.learning.paymentsystem.repository.ProcessedEventRepository;
import com.learning.paymentsystem.service.PaymentEventProcessingService;

@Service
public class PaymentEventProcessingServiceImpl implements PaymentEventProcessingService {
	private static final Logger log = LoggerFactory.getLogger(PaymentEventProcessingServiceImpl.class);
	private final ProcessedEventRepository processedEventRepository;

	public PaymentEventProcessingServiceImpl(ProcessedEventRepository processedEventRepository) {
		this.processedEventRepository = processedEventRepository;
	}
	
	
	@Override
	@Transactional
	public void process(PaymentCompletedEvent event) {
		// TODO Auto-generated method stub
		String eventId="PAYMENT_COMPLETED"+event.transactionId();
		if(processedEventRepository.existsById(eventId)) {
			log.info("Duplicate event ignored: {}",eventId);
			return;
		}
		ProcessedEvent processedEvent=new ProcessedEvent(eventId, "PAYMENT_COMPLETED");
		
		processedEventRepository.saveAndFlush(processedEvent);
		log.info("Processing payment event. Transaction ID:{}, Amount: {}",event.transactionId(),event.amount());
	}

}
