package com.strongroom.bank.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record UserRegistrationRequestDto(@NotBlank(message = "Email is required") @Email(message = "Invalid email format") String email,
                                         @NotBlank(message = "Password cannot be empty") String password)  {
}
