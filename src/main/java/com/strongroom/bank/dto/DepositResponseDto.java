package com.strongroom.bank.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record DepositResponseDto(Long depositId, String accountNumber, BigDecimal amount, LocalDateTime createdAt) {
}
