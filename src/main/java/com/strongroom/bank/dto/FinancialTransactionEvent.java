package com.strongroom.bank.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record FinancialTransactionEvent(EventType eventType, Long transactionId, String senderAccountNumber,
                                        String receiverAccountNumber, String accountNumber, BigDecimal amount,
                                        String fundingReference, LocalDateTime createdAt) {
    public enum EventType {
        TRANSFER_COMPLETED, DEPOSIT_COMPLETED
    }
}
