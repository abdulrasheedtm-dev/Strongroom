package com.strongroom.bank.dto;

public record RefreshTokenRotationResult(String refreshToken, Long userId, String role, String email) {
}
