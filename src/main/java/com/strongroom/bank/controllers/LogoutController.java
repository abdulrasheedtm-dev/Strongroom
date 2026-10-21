package com.strongroom.bank.controllers;

import com.strongroom.bank.dto.RefreshTokenRequestDto;
import com.strongroom.bank.service.LogoutService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth/v1")
public class LogoutController {
    private final LogoutService logoutService;

    public LogoutController(LogoutService logoutService) {
        this.logoutService = logoutService;
    }

    @PostMapping("/logout")
    public ResponseEntity<Boolean> logout(@Valid @RequestBody RefreshTokenRequestDto refreshTokenRequestDto) {
        boolean loggedOut = logoutService.logout(refreshTokenRequestDto.refreshToken());
        return ResponseEntity.ok(loggedOut);
    }
}
