package com.strongroom.bank.service;

import com.strongroom.bank.dto.LoginResponseDto;
import com.strongroom.bank.exception.BadRequestException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class AuthenticationService {
    private final AuthenticationManager authenticationManager;
    private final TokenIssuanceService tokenIssuanceService;
    private final RefreshTokenService refreshTokenService;

    public AuthenticationService(AuthenticationManager authenticationManager, TokenIssuanceService tokenIssuanceService, RefreshTokenService refreshTokenService) {
        this.authenticationManager = authenticationManager;
        this.tokenIssuanceService = tokenIssuanceService;
        this.refreshTokenService = refreshTokenService;
    }

    public LoginResponseDto login(String email, String rawPassword) {
        if (!StringUtils.hasText(email) || !StringUtils.hasText(rawPassword)) {
            throw new BadRequestException("Please check the credentials passed");
        }
        Authentication authentication = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(email, rawPassword));
        CustomUserDetails customUserDetails = (CustomUserDetails) authentication.getPrincipal();
        String accessToken = tokenIssuanceService.generateToken(authentication);
        String refreshToken = refreshTokenService.createRefreshToken(authentication);
        return new LoginResponseDto(customUserDetails.getUsername(), accessToken, refreshToken);


    }
}
