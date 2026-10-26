package com.strongroom.bank.dto;

import com.strongroom.bank.entity.AccountEntity;
import jakarta.validation.constraints.NotNull;

public record AccountStatusUpdateRequestDto(@NotNull AccountEntity.Status status) {
}
