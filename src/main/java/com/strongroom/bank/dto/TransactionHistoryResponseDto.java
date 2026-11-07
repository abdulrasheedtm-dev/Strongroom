package com.strongroom.bank.dto;

import com.strongroom.bank.entity.LedgerEntity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TransactionHistoryResponseDto(Long ledgerId, Long depositId, Long transferId, String accountNumber,
                                            LedgerEntity.EntryType entryType, BigDecimal amount,
                                            String senderAccountNumber, String receiverAccountNumber,
                                            LocalDateTime createdAt) {
}
