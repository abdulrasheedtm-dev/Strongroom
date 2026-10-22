package com.strongroom.bank.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class AccessTokenIssuer {
    private final JwtEncoder jwtEncoder;
    @Value("${STRONGROOM_IDENTIFIER}")
    private String strongRoomIssuer;
    @Value("${JWT_EXPIRATION}")
    private long expiry;

    public AccessTokenIssuer(JwtEncoder jwtEncoder) {
        this.jwtEncoder = jwtEncoder;
    }

    public String generateAccessToken(Long userId, String role) {
        Instant now = Instant.now();
        JwtClaimsSet jwtClaimsSet = JwtClaimsSet.builder()
                .issuer(strongRoomIssuer)
                .issuedAt(now)
                .expiresAt(now.plusMillis(expiry))
                .subject(String.valueOf(userId))
                .claim("role", role)
                .build();
        JwsHeader jwsHeader = JwsHeader.with(MacAlgorithm.HS256).build();
        JwtEncoderParameters parameters = JwtEncoderParameters.from(jwsHeader, jwtClaimsSet);
        return jwtEncoder.encode(parameters).getTokenValue();
    }
}
