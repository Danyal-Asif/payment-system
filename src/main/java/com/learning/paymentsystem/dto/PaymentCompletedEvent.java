package com.learning.paymentsystem.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PaymentCompletedEvent(
		Long transactionId,
        Long senderAccountId,
        Long receiverAccountId,
        BigDecimal  amount,
        LocalDateTime occurredAt
		) {
	
}
