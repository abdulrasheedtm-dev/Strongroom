package com.strongroom.bank.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TransferResponseDto(Long transferId, String senderAccountNumber, String receiverAccountNumber,
                                  BigDecimal amount,
                                  LocalDateTime createdAt) {
}
