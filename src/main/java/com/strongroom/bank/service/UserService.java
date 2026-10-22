package com.strongroom.bank.service;

import com.strongroom.bank.entity.UserEntity;
import com.strongroom.bank.exception.BadRequestException;
import com.strongroom.bank.exception.UserAlreadyExistsException;
import com.strongroom.bank.repository.UserRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.sql.SQLException;
import java.util.Locale;

@Service
public class UserService {
    private final PasswordEncoder passwordEncoder;
    private final UserRepository userRepository;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.passwordEncoder = passwordEncoder;
        this.userRepository = userRepository;
    }

    public void createCustomer(String email, String rawPassword) {
        try {
            if (!StringUtils.hasText(email) || !StringUtils.hasText(rawPassword)) {
                throw new BadRequestException("Please check the credentials passed");
            }
            String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);
            if (userRepository.findByEmail(normalizedEmail).isPresent()) {
                throw new UserAlreadyExistsException("User with this email already exist");
            }
            UserEntity userEntity = new UserEntity();
            userEntity.setEmail(normalizedEmail);
            userEntity.setPasswordHash(passwordEncoder.encode(rawPassword));
            userEntity.setEnabled(true);
            userRepository.save(userEntity);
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
    public void createAdmin(String email, String rawPassword)
    {
        try {
            if (!StringUtils.hasText(email) || !StringUtils.hasText(rawPassword)) {
                throw new BadRequestException("Please check the credentials passed");
            }
            String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);
            if (userRepository.findByEmail(normalizedEmail).isPresent()) {
                throw new UserAlreadyExistsException("User with this email already exist");
            }
            UserEntity userEntity = new UserEntity();
            userEntity.setEmail(normalizedEmail);
            userEntity.setPasswordHash(passwordEncoder.encode(rawPassword));
            userEntity.setRole(UserEntity.Role.ADMIN);
            userEntity.setEnabled(true);
            userRepository.save(userEntity);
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
