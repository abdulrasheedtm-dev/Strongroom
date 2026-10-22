package com.strongroom.bank.controllers;

import com.strongroom.bank.dto.CustomerResponseDto;
import com.strongroom.bank.service.CustomUserDetails;
import com.strongroom.bank.service.CustomerService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/customer/v1")
public class CustomerController {
    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @GetMapping("/me")
    public ResponseEntity<CustomerResponseDto> getMyProfile(Authentication authentication) {
        CustomUserDetails customUserDetails = (CustomUserDetails) authentication.getPrincipal();
        CustomerResponseDto response = customerService.getMyProfile(customUserDetails.getUserId());
        return ResponseEntity.ok(response);
    }
}
