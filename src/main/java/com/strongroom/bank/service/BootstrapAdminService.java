package com.strongroom.bank.service;

import com.strongroom.bank.entity.BootstrapEntity;
import com.strongroom.bank.entity.UserEntity;
import com.strongroom.bank.exception.BadRequestException;
import com.strongroom.bank.exception.ServiceUnavailableException;
import com.strongroom.bank.exception.UserAlreadyExistsException;
import com.strongroom.bank.repository.BootstrapRepository;
import com.strongroom.bank.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.sql.SQLException;
import java.util.Locale;

@Service
public class BootstrapAdminService {
    private final UserRepository userRepository;
    private final BootstrapRepository bootstrapRepository;
    private final PasswordEncoder passwordEncoder;
    @Value("${STRONGROOM_ADMIN_BOOTSTRAP_KEY}")
    private String bootstrapSecretKey;

    public BootstrapAdminService(UserRepository userRepository, BootstrapRepository bootstrapRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.bootstrapRepository = bootstrapRepository;
    }

    @Transactional
    public void bootstrapAdmin(String email, String password, String key) {
        try {
            if (!StringUtils.hasText(email) || !StringUtils.hasText(password) || !StringUtils.hasText(key)) {
                throw new BadRequestException("Please check the credentials passed");
            }
            if (!StringUtils.hasText(bootstrapSecretKey)) {
                throw new BadRequestException("The key has not been initialized");
            }
            if (!key.equals(bootstrapSecretKey)) {
                throw new BadRequestException("Invalid Secret Key");
            }
            BootstrapEntity entity = bootstrapRepository.findById(1L).orElseThrow(() -> new ServiceUnavailableException("Required service is down.Please try again."));
            if (!entity.isBootstrapAvailable()) {
                throw new BadRequestException("Initial Admin has already been created");
            }
            String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);
            UserEntity admin = new UserEntity();
            admin.setEmail(normalizedEmail);
            admin.setPasswordHash(passwordEncoder.encode(password));
            admin.setRole(UserEntity.Role.ADMIN);
            admin.setEnabled(true);
            userRepository.save(admin);
            entity.setBootstrapAvailable(false);
        } catch (DataIntegrityViolationException e) {
            Throwable rootCause = e.getRootCause();
            if (rootCause != null && rootCause instanceof SQLException sqlException) {
                if (sqlException.getErrorCode() == 1062) {
                    throw new UserAlreadyExistsException("Email already exists");
                }
            }
            throw e;
        }
    }
}
