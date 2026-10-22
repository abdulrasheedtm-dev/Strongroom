package com.strongroom.bank.controllers;

import com.strongroom.bank.dto.LoginResponseDto;
import com.strongroom.bank.dto.RefreshTokenRequestDto;
import com.strongroom.bank.dto.RefreshTokenRotationResult;
import com.strongroom.bank.service.RefreshTokenService;
import com.strongroom.bank.service.TokenIssuanceService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth/v1")
public class RefreshController {
    private final RefreshTokenService refreshTokenService;
    private final TokenIssuanceService tokenIssuanceService;

    public RefreshController(RefreshTokenService refreshTokenService, TokenIssuanceService tokenIssuanceService) {
        this.refreshTokenService = refreshTokenService;
        this.tokenIssuanceService = tokenIssuanceService;
    }

    @PostMapping("/refresh")
    public ResponseEntity<LoginResponseDto> refresh(@Valid @RequestBody RefreshTokenRequestDto refreshTokenRequestDto) {
        RefreshTokenRotationResult refreshTokenRotationResult = refreshTokenService.rotateRefreshToken(refreshTokenRequestDto.refreshToken());
        String newAccessToken =tokenIssuanceService.generateToken(refreshTokenRotationResult.userId(), refreshTokenRotationResult.role());
        LoginResponseDto loginResponseDto = new LoginResponseDto(refreshTokenRotationResult.email(), newAccessToken, refreshTokenRotationResult.refreshToken());
        return ResponseEntity.ok(loginResponseDto);
    }
}
