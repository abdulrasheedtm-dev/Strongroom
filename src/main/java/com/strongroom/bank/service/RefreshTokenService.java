package com.strongroom.bank.service;

import com.strongroom.bank.dto.RefreshTokenRotationResult;
import com.strongroom.bank.entity.RefreshTokenEntity;
import com.strongroom.bank.entity.RefreshTokenFamilyEntity;
import com.strongroom.bank.entity.UserEntity;
import com.strongroom.bank.exception.*;
import com.strongroom.bank.repository.RefreshTokenFamilyRepository;
import com.strongroom.bank.repository.RefreshTokenRepository;
import com.strongroom.bank.repository.UserRepository;
import com.strongroom.bank.utility.HashTokenUtility;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;

@Service
public class RefreshTokenService {
    private static final SecureRandom secureRandom = new SecureRandom();
    private static final Base64.Encoder base64encoder = Base64.getEncoder().withoutPadding();
    private final RefreshTokenRepository refreshTokenRepository;
    private final UserRepository userRepository;
    private final RefreshTokenFamilyRepository refreshTokenFamilyRepository;
    @Value("${REFRESH_TOKEN_EXPIRY_DAY}")
    private Long expiryDay;

    public RefreshTokenService(RefreshTokenRepository refreshTokenRepository, UserRepository userRepository, RefreshTokenFamilyRepository refreshTokenFamilyRepository) {
        this.refreshTokenRepository = refreshTokenRepository;
        this.userRepository = userRepository;
        this.refreshTokenFamilyRepository = refreshTokenFamilyRepository;
    }

    @Transactional
    public String createRefreshToken(Authentication authentication) {
        CustomUserDetails customUserDetails = (CustomUserDetails) authentication.getPrincipal();
        UserEntity user = userRepository.findById(customUserDetails.getUserId()).orElseThrow(() -> new UsernameNotFoundException("No user with this Id:" + customUserDetails.getUserId()));
        byte[] randomBytes = new byte[32];
        secureRandom.nextBytes(randomBytes);
        String rawRefreshToken = base64encoder.encodeToString(randomBytes);
        String hashedToken = HashTokenUtility.hashToken(rawRefreshToken);
        RefreshTokenFamilyEntity family = new RefreshTokenFamilyEntity();
        family.setUser(user);
        family = refreshTokenFamilyRepository.save(family);
        RefreshTokenEntity refreshToken = new RefreshTokenEntity();
        refreshToken.setUser(user);
        refreshToken.setFamily(family);
        refreshToken.setTokenHash(hashedToken);
        refreshToken.setExpiresAt(LocalDateTime.now().plusDays(expiryDay));
        refreshTokenRepository.save(refreshToken);
        return rawRefreshToken;
    }

    @Transactional(noRollbackFor = TokenReuseDetectedException.class)
    public RefreshTokenRotationResult rotateRefreshToken(String rawRefreshToken) {
        LocalDateTime now = LocalDateTime.now();
        if (!StringUtils.hasText(rawRefreshToken)) {
            throw new BadRequestException("No token provided");
        }
        String existingTokenHash = HashTokenUtility.hashToken(rawRefreshToken);
        RefreshTokenEntity existingRefreshToken = refreshTokenRepository.findByTokenHash(existingTokenHash).orElseThrow(() -> new BadRequestException("No such token exists"));
        RefreshTokenFamilyEntity family = refreshTokenFamilyRepository.findById(existingRefreshToken.getFamily().getId()).orElseThrow(() -> new BadRequestException("No such family exists"));
        if (family.getRevokedAt() != null) {
            throw new UnauthorizedException("Your session is no longer available. Please sign in again");
        }
        RefreshTokenEntity refreshToken = refreshTokenRepository.findById(existingRefreshToken.getId()).orElseThrow(() -> new BadRequestException("No such token exists"));
        if (refreshToken.getRevokedAt() != null) {
            family.setRevokedAt(now);
            throw new TokenReuseDetectedException("Token reuse detected");
        }
        if (!refreshToken.getExpiresAt().isAfter(now)) {
            throw new TokenExpiredException("This session is no longer active. Please login again.");
        }
        UserEntity user = userRepository.findById(refreshToken.getUser().getId()).orElseThrow(() -> new UserNotFoundException("No user found with this ID:" + refreshToken.getUser().getId()));
        if (!user.isEnabled()) {
            throw new DeactivatedUserException("An inactive user cannot gain access.");
        }
        refreshToken.setRevokedAt(now);
        byte[] randomBytes = new byte[32];
        secureRandom.nextBytes(randomBytes);
        String newRefreshToken = base64encoder.encodeToString(randomBytes);
        String newRefreshTokenHash = HashTokenUtility.hashToken(newRefreshToken);
        RefreshTokenEntity refreshTokenEntity = new RefreshTokenEntity();
        refreshTokenEntity.setUser(user);
        refreshTokenEntity.setFamily(family);
        refreshTokenEntity.setExpiresAt(now.plusDays(expiryDay));
        refreshTokenEntity.setTokenHash(newRefreshTokenHash);
        refreshTokenRepository.save(refreshTokenEntity);
        return new RefreshTokenRotationResult(newRefreshToken, user.getId(), user.getRole().name(), user.getEmail());
    }
}
