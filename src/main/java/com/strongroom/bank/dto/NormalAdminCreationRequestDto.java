package com.strongroom.bank.dto;

import jakarta.validation.constraints.NotBlank;

public record NormalAdminCreationRequestDto(@NotBlank String email,@NotBlank String password) {
}
