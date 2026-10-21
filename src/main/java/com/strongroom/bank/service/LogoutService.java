package com.strongroom.bank.service;

import com.strongroom.bank.entity.RefreshTokenEntity;
import com.strongroom.bank.exception.BadRequestException;
import com.strongroom.bank.repository.RefreshTokenRepository;
import com.strongroom.bank.utility.HashTokenUtility;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class LogoutService {
    private final RefreshTokenRepository refreshTokenRepository;

    public LogoutService(RefreshTokenRepository refreshTokenRepository) {
        this.refreshTokenRepository = refreshTokenRepository;
    }

    @Transactional
    public boolean logout(String rawRefreshToken) {
        if (!StringUtils.hasText(rawRefreshToken)) {
            throw new BadRequestException("No token provided");
        }
        String hashedRefreshToken = HashTokenUtility.hashToken(rawRefreshToken);
        RefreshTokenEntity checkToken = refreshTokenRepository.findByTokenHash(hashedRefreshToken).orElseThrow(() -> new BadRequestException("No token found"));
        List<RefreshTokenEntity> findSessionFamilies = refreshTokenRepository.findByTokenFamilyId(checkToken.getTokenFamilyId());
        for (RefreshTokenEntity foundSession : findSessionFamilies) {
            if (foundSession.getRevokedAt() == null) {
                foundSession.setRevokedAt(LocalDateTime.now());
            }
        }
        refreshTokenRepository.saveAll(findSessionFamilies);
        return true;
    }
}
