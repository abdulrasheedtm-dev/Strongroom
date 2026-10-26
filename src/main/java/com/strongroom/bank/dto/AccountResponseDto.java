package com.strongroom.bank.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record AccountResponseDto(Long id, String accountNumber, BigDecimal balance, String status, LocalDateTime createdAt) {
}
