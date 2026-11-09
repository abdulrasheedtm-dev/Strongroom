package com.strongroom.bank.controllers;

import com.strongroom.bank.dto.TransactionHistoryResponseDto;
import com.strongroom.bank.entity.UserEntity;
import com.strongroom.bank.exception.UserNotFoundException;
import com.strongroom.bank.repository.UserRepository;
import com.strongroom.bank.service.TransactionHistoryService;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/customer/v1")
public class TransactionHistoryController {
    private final TransactionHistoryService transactionHistoryService;
    private final UserRepository userRepository;

    public TransactionHistoryController(TransactionHistoryService transactionHistoryService, UserRepository userRepository) {
        this.transactionHistoryService = transactionHistoryService;
        this.userRepository = userRepository;
    }

    @GetMapping("/transactions")
    public ResponseEntity<Page<TransactionHistoryResponseDto>> transactions(Authentication authentication, @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        Jwt principle = (Jwt) authentication.getPrincipal();
        UserEntity user = userRepository.findById(Long.valueOf(principle.getSubject())).orElseThrow(() -> new UserNotFoundException("No user found with this ID:" + principle.getSubject()));
        Page<TransactionHistoryResponseDto> transactions = transactionHistoryService.transactions(user.getId(), page, size);
        return ResponseEntity.ok().body(transactions);
    }

    @GetMapping("/transactions/{accountNumber}")
    public ResponseEntity<Page<TransactionHistoryResponseDto>> getTransactionByAccountNumber(Authentication authentication, @PathVariable("accountNumber") String accountNumber, @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        Jwt principle = (Jwt) authentication.getPrincipal();
        UserEntity user = userRepository.findById(Long.valueOf(principle.getSubject())).orElseThrow(() -> new UserNotFoundException("No user found with this ID:" + principle.getSubject()));
        Page<TransactionHistoryResponseDto> transactions = transactionHistoryService.getByAccountNumber(user, accountNumber, page, size);
        return ResponseEntity.ok().body(transactions);
    }

}
