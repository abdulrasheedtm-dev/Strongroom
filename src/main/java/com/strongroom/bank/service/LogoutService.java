package com.strongroom.bank.service;

import com.strongroom.bank.entity.RefreshTokenEntity;
import com.strongroom.bank.entity.RefreshTokenFamilyEntity;
import com.strongroom.bank.exception.BadRequestException;
import com.strongroom.bank.repository.RefreshTokenFamilyRepository;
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
    private final RefreshTokenFamilyRepository refreshTokenFamilyRepository;

    public LogoutService(RefreshTokenRepository refreshTokenRepository, RefreshTokenFamilyRepository refreshTokenFamilyRepository) {
        this.refreshTokenRepository = refreshTokenRepository;
        this.refreshTokenFamilyRepository = refreshTokenFamilyRepository;

    }

    @Transactional
    public boolean logout(String rawRefreshToken) {
        if (!StringUtils.hasText(rawRefreshToken)) {
            throw new BadRequestException("No token provided");
        }
        String hashedRefreshToken = HashTokenUtility.hashToken(rawRefreshToken);
        RefreshTokenEntity checkToken = refreshTokenRepository.findByTokenHash(hashedRefreshToken).orElseThrow(() -> new BadRequestException("No token found"));
        RefreshTokenFamilyEntity family = refreshTokenFamilyRepository.findById(checkToken.getFamily().getId()).orElseThrow(() -> new BadRequestException("No such family exists"));
        family.setRevokedAt(LocalDateTime.now());
        return true;
    }
}
