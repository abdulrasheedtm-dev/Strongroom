package com.strongroom.bank.dto;

public record LoginResponseDto(String email,
                               String accessToken,
                               String refreshToken) {
}
