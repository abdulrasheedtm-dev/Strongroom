package com.strongroom.bank.dto;


import jakarta.validation.constraints.NotNull;

public record CustomerStatusUpdateRequestDto(@NotNull Boolean enabled) {
}
