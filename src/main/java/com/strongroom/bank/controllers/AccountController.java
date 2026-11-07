package com.strongroom.bank.controllers;

import com.strongroom.bank.dto.AccountResponseDto;
import com.strongroom.bank.entity.UserEntity;
import com.strongroom.bank.exception.UserNotFoundException;
import com.strongroom.bank.repository.UserRepository;
import com.strongroom.bank.service.AccountService;
import com.strongroom.bank.service.CustomUserDetails;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/customer/v1")
public class AccountController {
    private final AccountService accountService;
    private final UserRepository userRepository;

    public AccountController(AccountService accountService, UserRepository userRepository) {
        this.accountService = accountService;
        this.userRepository = userRepository;
    }

    @PostMapping("/accounts")
    public ResponseEntity<AccountResponseDto> createAccount(Authentication authentication) {
        Jwt principle = (Jwt) authentication.getPrincipal();
        UserEntity user = userRepository.findById(Long.valueOf(principle.getSubject())).orElseThrow(() -> new UserNotFoundException("No user found with this ID:" + principle.getSubject()));
        AccountResponseDto account = accountService.createAccount(user.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(account);
    }

    @GetMapping("/accounts")
    public ResponseEntity<List<AccountResponseDto>> getMyAccounts(Authentication authentication) {
        Jwt principle = (Jwt) authentication.getPrincipal();
        UserEntity user = userRepository.findById(Long.valueOf(principle.getSubject())).orElseThrow(() -> new UserNotFoundException("No user found with this ID:" + principle.getSubject()));
        List<AccountResponseDto> accounts = accountService.getMyAccounts(user.getId());
        return ResponseEntity.ok().body(accounts);
    }
}
