package com.strongroom.bank.controllers;

import com.strongroom.bank.dto.CustomerResponseDto;
import com.strongroom.bank.entity.UserEntity;
import com.strongroom.bank.exception.UserNotFoundException;
import com.strongroom.bank.repository.UserRepository;
import com.strongroom.bank.service.CustomUserDetails;
import com.strongroom.bank.service.CustomerService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/customer/v1")
public class CustomerController {
    private final CustomerService customerService;
    private final UserRepository userRepository;

    public CustomerController(CustomerService customerService, UserRepository userRepository) {
        this.customerService = customerService;
        this.userRepository = userRepository;
    }

    @GetMapping("/me")
    public ResponseEntity<CustomerResponseDto> getMyProfile(Authentication authentication) {
        Jwt principle = (Jwt) authentication.getPrincipal();
        UserEntity user = userRepository.findById(Long.valueOf(principle.getSubject())).orElseThrow(() -> new UserNotFoundException("No user found with this ID:" + principle.getSubject()));
        CustomerResponseDto response = customerService.getMyProfile(user.getId());
        return ResponseEntity.ok(response);
    }
}
