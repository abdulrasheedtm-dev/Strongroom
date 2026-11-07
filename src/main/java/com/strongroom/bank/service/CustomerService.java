package com.strongroom.bank.service;

import com.strongroom.bank.dto.CustomerResponseDto;
import com.strongroom.bank.entity.UserEntity;
import com.strongroom.bank.exception.BadRequestException;
import com.strongroom.bank.exception.ForbiddenException;
import com.strongroom.bank.exception.UserNotFoundException;
import com.strongroom.bank.repository.UserRepository;
import org.springframework.stereotype.Service;

@Service
public class CustomerService {
    private final UserRepository userRepository;

    public CustomerService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public CustomerResponseDto getMyProfile(Long userId) {
        if (userId == null) {
            throw new BadRequestException("User ID has not been provided.");
        }
        UserEntity userEntity = userRepository.findById(userId).orElseThrow(() -> new UserNotFoundException("No user with this ID exists:" + userId));
        if (userEntity.getRole() != UserEntity.Role.CUSTOMER) {
            throw new ForbiddenException("An admin cannot access customer endpoint");
        }
        return new CustomerResponseDto(userEntity.getId(), userEntity.getEmail());
    }
}
