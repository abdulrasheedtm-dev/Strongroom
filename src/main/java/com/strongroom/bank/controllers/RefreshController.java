package com.strongroom.bank.controllers;

import com.strongroom.bank.dto.LoginResponseDto;
import com.strongroom.bank.dto.RefreshTokenRequestDto;
import com.strongroom.bank.dto.RefreshTokenRotationResult;
import com.strongroom.bank.service.AccessTokenIssuer;
import com.strongroom.bank.service.RefreshTokenService;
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
    private final AccessTokenIssuer accessTokenIssuer;

    public RefreshController(RefreshTokenService refreshTokenService, AccessTokenIssuer accessTokenIssuer) {
        this.refreshTokenService = refreshTokenService;
        this.accessTokenIssuer = accessTokenIssuer;
    }

    @PostMapping("/refresh")
    public ResponseEntity<LoginResponseDto> refresh(@Valid @RequestBody RefreshTokenRequestDto refreshTokenRequestDto) {
        RefreshTokenRotationResult refreshTokenRotationResult = refreshTokenService.rotateRefreshToken(refreshTokenRequestDto.refreshToken());
        String newAccessToken = accessTokenIssuer.generateAccessToken(refreshTokenRotationResult.userId(), refreshTokenRotationResult.role());
        LoginResponseDto loginResponseDto = new LoginResponseDto(refreshTokenRotationResult.email(), newAccessToken, refreshTokenRotationResult.refreshToken());
        return ResponseEntity.ok(loginResponseDto);
    }
}
