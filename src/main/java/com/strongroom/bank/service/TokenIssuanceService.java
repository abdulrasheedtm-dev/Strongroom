package com.strongroom.bank.service;

import com.strongroom.bank.exception.BadRequestException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class TokenIssuanceService {
    private final AccessTokenIssuer accessTokenIssuer;

    public TokenIssuanceService(AccessTokenIssuer accessTokenIssuer) {
        this.accessTokenIssuer = accessTokenIssuer;
    }

    public String generateToken(Authentication authentication) {

        CustomUserDetails customUserDetails = (CustomUserDetails) authentication.getPrincipal();
        return accessTokenIssuer.generateAccessToken(customUserDetails.getUserId(), customUserDetails.getRole());
    }

    public String generateToken(Long userId, String role) {
        if (userId == null || !StringUtils.hasText(role)) {
            throw new BadRequestException("Check the credentials passed.");
        }
        return accessTokenIssuer.generateAccessToken(userId, role);
    }
}
