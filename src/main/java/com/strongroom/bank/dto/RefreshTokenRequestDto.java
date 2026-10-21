package com.strongroom.bank.dto;

import jakarta.validation.constraints.NotBlank;

public record RefreshTokenRequestDto(@NotBlank(message = "Refresh token must be provided") String refreshToken) {
}
