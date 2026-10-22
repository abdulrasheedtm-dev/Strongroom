package com.strongroom.bank.service;

import com.strongroom.bank.dto.AdminCustomerResponseDto;
import com.strongroom.bank.entity.UserEntity;
import com.strongroom.bank.exception.BadRequestException;
import com.strongroom.bank.exception.UserNotFoundException;
import com.strongroom.bank.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AdminService {
    private final UserRepository userRepository;

    public AdminService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public List<AdminCustomerResponseDto> getAllCustomers() {
        List<UserEntity> userEntity = userRepository.findAllByRole(UserEntity.Role.CUSTOMER);
        return userEntity.stream()
                .map(customer -> new AdminCustomerResponseDto(customer.getId(), customer.getEmail(), customer.isEnabled()))
                .toList();
    }

    @Transactional
    public boolean updateCustomerStatus(Long userId, boolean enabled) {
        if (userId == null) {
            throw new BadRequestException("User ID has not been provided");
        }
        UserEntity userEntities = userRepository.findById(userId).orElseThrow(() -> new UserNotFoundException("No user with this ID:" + userId));
        boolean isEnabled = userEntities.isEnabled();
        if (userEntities.getRole()==UserEntity.Role.ADMIN) {
            throw new BadRequestException("An Admin cannot be modified through the customer-status endpoint");
        }
        if (isEnabled == enabled) {
            return true;
        }
        userEntities.setEnabled(enabled);
        userRepository.save(userEntities);
        return true;
    }
}
