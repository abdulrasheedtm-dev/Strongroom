package com.strongroom.bank.service;

import com.strongroom.bank.entity.UserEntity;
import com.strongroom.bank.exception.AccessDeniedException;
import com.strongroom.bank.exception.BadRequestException;
import com.strongroom.bank.exception.DeactivatedUserException;
import com.strongroom.bank.exception.UserNotFoundException;
import com.strongroom.bank.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class TokenIssuanceService {
    private final AccessTokenIssuer accessTokenIssuer;
    private final UserRepository userRepository;

    public TokenIssuanceService(AccessTokenIssuer accessTokenIssuer, UserRepository userRepository) {
        this.accessTokenIssuer = accessTokenIssuer;
        this.userRepository = userRepository;
    }

    public String generateToken(Authentication authentication) {

        CustomUserDetails customUserDetails = (CustomUserDetails) authentication.getPrincipal();
        return accessTokenIssuer.generateAccessToken(customUserDetails.getUserId(), customUserDetails.getRole());
    }

    public String generateToken(Long userId, String role) {
        if (userId == null || !StringUtils.hasText(role)) {
            throw new BadRequestException("Check the credentials passed.");
        }
        UserEntity user = userRepository.findById(userId).orElseThrow(() -> new UserNotFoundException("No user found with this ID:" + userId));
        if (!user.isEnabled()) {
            throw new DeactivatedUserException("An inactive user cannot acquire access");
        }
        return accessTokenIssuer.generateAccessToken(userId, role);
    }
}
