package com.strongroom.bank.controllers;

import com.strongroom.bank.dto.UserRegistrationRequestDto;
import com.strongroom.bank.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth/v1")
public class UserController {
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }
    @PostMapping("/register")
    public ResponseEntity<Void> registerCustomer(@Valid @RequestBody UserRegistrationRequestDto userRegistrationRequestDto) {
        userService.createCustomer(userRegistrationRequestDto.email(), userRegistrationRequestDto.password());
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }
}
