package com.strongroom.bank.service;

import com.strongroom.bank.dto.RefreshTokenRotationResult;
import com.strongroom.bank.entity.RefreshTokenEntity;
import com.strongroom.bank.entity.UserEntity;
import com.strongroom.bank.exception.BadRequestException;
import com.strongroom.bank.exception.TokenExpiredException;
import com.strongroom.bank.exception.TokenReuseDetectedException;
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
import java.util.List;
import java.util.UUID;

@Service
public class RefreshTokenService {
    private static final SecureRandom secureRandom = new SecureRandom();
    private static final Base64.Encoder base64encoder = Base64.getEncoder().withoutPadding();
    private final RefreshTokenRepository refreshTokenRepository;
    private final UserRepository userRepository;
    @Value("${REFRESH_TOKEN_EXPIRY_DAY}")
    private Long expiryDay;

    public RefreshTokenService(RefreshTokenRepository refreshTokenRepository, UserRepository userRepository) {
        this.refreshTokenRepository = refreshTokenRepository;
        this.userRepository = userRepository;
    }

    public String createRefreshToken(Authentication authentication) {
        CustomUserDetails customUserDetails = (CustomUserDetails) authentication.getPrincipal();
        UserEntity user = userRepository.findById(customUserDetails.getUserId()).orElseThrow(() -> new UsernameNotFoundException("No user with this Id:" + customUserDetails.getUserId()));
        byte[] randomBytes = new byte[32];
        secureRandom.nextBytes(randomBytes);
        String rawRefreshToken = base64encoder.encodeToString(randomBytes);
        String hashedToken = HashTokenUtility.hashToken(rawRefreshToken);
        UUID familyId = UUID.randomUUID();
        RefreshTokenEntity refreshTokenEntity = new RefreshTokenEntity();
        refreshTokenEntity.setUser(user);
        refreshTokenEntity.setTokenFamilyId(familyId);
        refreshTokenEntity.setTokenHash(hashedToken);
        refreshTokenEntity.setExpiresAt(LocalDateTime.now().plusDays(expiryDay));
        refreshTokenRepository.save(refreshTokenEntity);
        return rawRefreshToken;
    }

    @Transactional
    public RefreshTokenRotationResult rotateRefreshToken(String rawRefreshToken) {
        LocalDateTime now = LocalDateTime.now();
        if (!StringUtils.hasText(rawRefreshToken)) {
            throw new BadRequestException("No token provided");
        }
        String existingTokenHash = HashTokenUtility.hashToken(rawRefreshToken);
        RefreshTokenEntity existingRefreshToken = refreshTokenRepository.findByTokenHash(existingTokenHash).orElseThrow(() -> new BadRequestException("No such token exists"));
        if (!existingRefreshToken.getExpiresAt().isAfter(now)) {
            throw new TokenExpiredException("This session is no longer active. Please login again.");
        }
        LocalDateTime revokedAt = existingRefreshToken.getRevokedAt();
        if (revokedAt != null) {
            List<RefreshTokenEntity> reusedTokenSessions = refreshTokenRepository.findByTokenFamilyId(existingRefreshToken.getTokenFamilyId());
            for (RefreshTokenEntity reusedTokenSession : reusedTokenSessions) {
                if (reusedTokenSession.getRevokedAt() == null) {
                    reusedTokenSession.setRevokedAt(now);
                }
            }
            refreshTokenRepository.saveAll(reusedTokenSessions);
            throw new TokenReuseDetectedException("Token reuse detected");
        }
        existingRefreshToken.setRevokedAt(now);
        refreshTokenRepository.save(existingRefreshToken);
        byte[] randomBytes = new byte[32];
        secureRandom.nextBytes(randomBytes);
        String newRefreshToken = base64encoder.encodeToString(randomBytes);
        String newRefreshTokenHash = HashTokenUtility.hashToken(newRefreshToken);
        RefreshTokenEntity refreshTokenEntity = new RefreshTokenEntity();
        refreshTokenEntity.setUser(existingRefreshToken.getUser());
        refreshTokenEntity.setTokenFamilyId(existingRefreshToken.getTokenFamilyId());
        refreshTokenEntity.setExpiresAt(now.plusDays(expiryDay));
        refreshTokenEntity.setTokenHash(newRefreshTokenHash);
        refreshTokenRepository.save(refreshTokenEntity);
        return new RefreshTokenRotationResult(newRefreshToken, refreshTokenEntity.getUser().getId(), refreshTokenEntity.getUser().getRole().name(), refreshTokenEntity.getUser().getEmail());
    }
}
