package com.strongroom.bank.controllers;

import com.strongroom.bank.dto.AccountResponseDto;
import com.strongroom.bank.entity.UserEntity;
import com.strongroom.bank.exception.UserNotFoundException;
import com.strongroom.bank.repository.UserRepository;
import com.strongroom.bank.service.AccountService;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;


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
    public ResponseEntity<Page<AccountResponseDto>> getMyAccounts(Authentication authentication, @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        Jwt principle = (Jwt) authentication.getPrincipal();
        UserEntity user = userRepository.findById(Long.valueOf(principle.getSubject())).orElseThrow(() -> new UserNotFoundException("No user found with this ID:" + principle.getSubject()));
        Page<AccountResponseDto> accounts = accountService.getMyAccounts(user.getId(), page, size);
        return ResponseEntity.ok().body(accounts);
    }
}
