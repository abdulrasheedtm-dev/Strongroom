package com.strongroom.bank.dto;

import jakarta.validation.constraints.NotBlank;

public record AdminBootStrapRequestDto(@NotBlank String strongRoomSecretKey,@NotBlank String email,@NotBlank String password) {
}
