package com.strongroom.bank.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UserRegistrationRequestDto(
        @NotBlank(message = "Email is required") @Email(message = "Invalid email format") String email,
        @NotBlank @Size(min = 8, max = 72, message = "Password must be between 8 to 72 characters") @Pattern(regexp = "^(?=.*\\d)(?=.*[a-z])(?=.*[A-Z])(?=.*[^A-Za-z0-9]).{8,}$", message = "Must contain digits, upper/lower case, and special characters") String password) {
}
